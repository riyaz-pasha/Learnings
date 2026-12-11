# **2484. Count Palindromic Subsequences**

**Difficulty:** Hard\
**Pattern:** Dynamic Programming / Prefix-Suffix Frequency Counting\
**Optimal Time Complexity:** \\(O(n \times 10^2)\\)\
**Optimal Space Complexity:** \\(O(10^2)\\)

## **0. Simplify the problem statement**

We are given a string containing only digits (`0`–`9`).

We need to count all subsequences of **exactly length 5** that form a palindrome.

A palindrome of length 5 must have this structure:

\\[ \boxed{a \quad b \quad c \quad b \quad a} \\]

For example:

- `10301` → palindrome.
- `12321` → palindrome.
- `00000` → palindrome.
- `12345` → not a palindrome.

The important observation is that we don't need to enumerate every subsequence.

We only need to count combinations of five positions satisfying:

\\[ s[i] = s[i+4] \\]

\\[ s[i+1] = s[i+3] \\]

The middle character can be anything.

For example, in:

```
s = "103301"
```

We can select positions that produce:

```
1 0 3 0 1
```

There are two ways to select these positions, so the answer is `2`.

**Important:** Subsequences are counted by their selected indices, not by their resulting string values. Two identical palindrome strings formed using different indices count separately.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Can the string contain only digits?**

   Why: If the alphabet is limited to 10 digits, we can use fixed-size frequency arrays instead of hash maps.
2. **Are repeated characters allowed?**

   Why: Yes, and this matters because strings like `"00000"` must count every possible selection of five indices.
3. **Does order matter?**

   Why: Yes. A subsequence must preserve the original relative ordering of indices.
4. **Can the answer exceed the integer range?**

   Why: Yes. We must use `long` for intermediate calculations and return the result modulo \\(10^9+7\\).
5. **What is the maximum input length?**

   Why: Since \\(n \leq 10^4\\), an \\(O(n \times 100)\\) solution is efficient.

## **2. Core intuition: Fix the middle character**

This is the most important observation in the problem.

Every length-5 palindrome looks like:

```
a b c b a
    ^
  middle
```

Instead of generating all possible subsequences, imagine fixing the middle character.

Suppose we fix index `i` as the middle.

Then we need to find:

- Two indices to the left of `i` forming a pair `(a, b)`.
- Two indices to the right of `i` forming the same pair `(b, a)`.

In other words:

```
LEFT                  RIGHT

a       b       c       b       a
|       |       |       |       |
i1      i2      i       i3      i4
```

If the number of ways to choose pair `(a, b)` on the left is `L[a][b]`, and the number of ways to choose pair `(a, b)` on the right is `R[a][b]`, then:

\\[ \text{Palindromes centered at } i = \sum\_{a=0}^{9}\sum\_{b=0}^{9} L[a][b] \times R[a][b] \\]

Why does this work?

Because each left pair `(a, b)` combines with each right pair `(b, a)` to produce:

\\[ a \\; b \\; s[i] \\; b \\; a \\]

The number of combinations is simply the product of the two frequencies.

We can move the middle index from left to right while maintaining these pair frequencies.

This avoids recomputing them for every position.

## **3. Visualize the optimal approach**

Consider a middle index `i`.

We maintain four frequency structures:

| Structure          | Meaning                                    |
| ------------------ | ------------------------------------------ |
| `leftFreq[d]`      | Number of digit `d` occurrences before `i` |
| `rightFreq[d]`     | Number of digit `d` occurrences after `i`  |
| `leftPairs[a][b]`  | Number of pairs `(a,b)` before `i`         |
| `rightPairs[a][b]` | Number of pairs `(a,b)` after `i`          |

The key is to update these structures in constant time per digit.

### **How do we update them?**

When moving the middle from index `i` to `i + 1`:

**Step 1: Remove the current character from the right side.**

Suppose the current digit is `x`.

For every digit `b`:

```
rightPairs[x][b] -= rightFreq[b];
```

Why?

All pairs beginning with the current `x` and ending with a digit `b` are no longer entirely on the right.

Also:

```
rightFreq[x]--;
```

**Step 2: Count palindromes centered at the current index.**

```
answer += leftPairs[a][b] * rightPairs[a][b];
```

for all possible digit pairs.

**Step 3: Move the current character to the left side.**

For every digit `a`:

```
leftPairs[a][x] += leftFreq[a];
```

Why?

Every previously encountered digit `a` can form a new pair `(a, x)` with the current character.

Finally:

```
leftFreq[x]++;
```

### **Diagram**

\#chatgpt-mermaid-\_r_5eu\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_5eu\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_5eu\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_5eu\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_5eu\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_5eu\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_5eu\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_5eu\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_5eu\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_5eu\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5eu\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5eu\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_5eu\_ p{margin:0;}#chatgpt-mermaid-\_r_5eu\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_5eu\_ .label text,#chatgpt-mermaid-\_r_5eu\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ .node rect,#chatgpt-mermaid-\_r_5eu\_ .node circle,#chatgpt-mermaid-\_r_5eu\_ .node ellipse,#chatgpt-mermaid-\_r_5eu\_ .node polygon,#chatgpt-mermaid-\_r_5eu\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .rough-node .label text,#chatgpt-mermaid-\_r_5eu\_ .node .label text,#chatgpt-mermaid-\_r_5eu\_ .image-shape .label,#chatgpt-mermaid-\_r_5eu\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_5eu\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .rough-node .label,#chatgpt-mermaid-\_r_5eu\_ .node .label,#chatgpt-mermaid-\_r_5eu\_ .image-shape .label,#chatgpt-mermaid-\_r_5eu\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_5eu\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_5eu\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5eu\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5eu\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_5eu\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_5eu\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_5eu\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_5eu\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_5eu\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_5eu\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5eu\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_5eu\_ .icon-shape,#chatgpt-mermaid-\_r_5eu\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_5eu\_ .icon-shape p,#chatgpt-mermaid-\_r_5eu\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_5eu\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_5eu\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_5eu\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_5eu\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_5eu\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_5eu\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_5eu\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_5eu\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_5eu\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5eu\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_5eu\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5eu\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_5eu\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_5eu\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_5eu\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_5eu\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .node rect,#chatgpt-mermaid-\_r_5eu\_ .node circle,#chatgpt-mermaid-\_r_5eu\_ .node ellipse,#chatgpt-mermaid-\_r_5eu\_ .node polygon,#chatgpt-mermaid-\_r_5eu\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_5eu\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_5eu\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_5eu\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_5eu\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5eu\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Initialize right frequenciesand pairsChoose current index asmiddleRemove current digit fromright pairsCount matching left and rightpairsAdd current digit to left pairsMove to next indexMore characters?Return answer modulo 10^9+ 7YesNo

Notice that we never enumerate subsequences. We only maintain counts of possible digit pairs.

## **4. All possible solutions**

### **Approach 1: Brute force — Generate all subsequences**

The most straightforward solution is to select every possible combination of five indices and check whether the resulting subsequence is a palindrome.

For indices:

\\[ i < j < k < l < m \\]

We check:

\\[ s[i] = s[m] \quad \text{and} \quad s[j] = s[l] \\]

The middle character `s[k]` can be anything.

```

class Solution {

    private static final long MOD = 1_000_000_007L;

    public int countPalindromes(String s) {
        int n = s.length();
        long answer = 0;

        // Generate every possible subsequence of length 5.
        // Five nested loops enumerate all combinations of indices.
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                for (int k = j + 1; k < n; k++) {
                    for (int l = k + 1; l < n; l++) {
                        for (int m = l + 1; m < n; m++) {

                            // A length-5 palindrome has the structure:
                            // a b c b a
                            if (s.charAt(i) == s.charAt(m) &&
                                s.charAt(j) == s.charAt(l)) {

                                answer++;
                            }
                        }
                    }
                }
            }
        }

        return (int) (answer % MOD);
    }
}

/*
TIME COMPLEXITY: O(n^5)

Five nested loops enumerate all possible combinations
of five indices.

SPACE COMPLEXITY: O(1)

Only a few variables are used.
*/

```

**Why this is not acceptable:**

For \\(n = 10^4\\), enumerating five-index combinations is computationally infeasible.

We need to avoid generating subsequences.

### **Approach 2: Dynamic Programming / Prefix-Suffix Pair Counting**

We can precompute pair frequencies on both sides of every possible middle index.

For each middle index, calculate:

\\[ \sum\_{a=0}^{9}\sum\_{b=0}^{9} leftPairs[a][b] \times rightPairs[a][b] \\]

This takes \\(O(100)\\) per middle position.

However, storing pair frequencies for every prefix and suffix requires \\(O(100n)\\) space.

We can reduce this space further by maintaining the frequencies dynamically.

### **Approach 3: Optimal — Rolling Pair Frequencies**

This is the approach I would recommend in an interview.

```

class Solution {

    private static final long MOD = 1_000_000_007L;
    private static final int DIGITS = 10;

    public int countPalindromes(String s) {

        int n = s.length();

        // Single-digit frequencies on the left and right of the middle.
        long[] leftFreq = new long[DIGITS];
        long[] rightFreq = new long[DIGITS];

        // Pair frequencies:
        //
        // leftPairs[a][b]:
        // Number of index pairs (i, j), where i < j < middle,
        // such that s[i] = a and s[j] = b.
        //
        // rightPairs[a][b]:
        // Number of index pairs (i, j), where middle < i < j,
        // such that s[i] = a and s[j] = b.
        long[][] leftPairs = new long[DIGITS][DIGITS];
        long[][] rightPairs = new long[DIGITS][DIGITS];

        // -------------------------------------------------
        // STEP 1: Initialize all characters on the right.
        // -------------------------------------------------

        for (int i = 0; i < n; i++) {
            rightFreq[s.charAt(i) - '0']++;
        }

        // -------------------------------------------------
        // STEP 2: Build all ordered pair frequencies on right.
        // -------------------------------------------------

        // seen[a] represents the number of occurrences of
        // digit a encountered before the current position.
        long[] seen = new long[DIGITS];

        for (int i = 0; i < n; i++) {

            int current = s.charAt(i) - '0';

            // Every previously encountered digit 'a' can form
            // a pair (a, current).
            for (int a = 0; a < DIGITS; a++) {
                rightPairs[a][current] += seen[a];
            }

            seen[current]++;
        }

        // -------------------------------------------------
        // STEP 3: Move the middle from left to right.
        // -------------------------------------------------

        long answer = 0;

        for (int middle = 0; middle < n; middle++) {

            int current = s.charAt(middle) - '0';

            // ---------------------------------------------
            // STEP 3A: Remove current character from right.
            // ---------------------------------------------

            // First remove the current character from its
            // single-digit frequency.
            //
            // After this, rightFreq contains only characters
            // strictly after the current middle index.
            rightFreq[current]--;

            // Remove every pair whose first character is
            // the current character.
            //
            // For every digit b, there are rightFreq[b]
            // pairs (current, b) starting at this position.
            //
            // These pairs must no longer be counted on the right.
            for (int b = 0; b < DIGITS; b++) {
                rightPairs[current][b] -= rightFreq[b];
            }

            // ---------------------------------------------
            // STEP 3B: Count palindromes centered here.
            // ---------------------------------------------

            // A palindrome has the structure:
            //
            //      a b x b a
            //
            // leftPairs[a][b] counts possible left pairs.
            // rightPairs[a][b] counts possible matching right
            // pairs (a, b), which correspond to (b, a)
            // when read from the center outward.
            //
            // Every left combination can be combined with
            // every matching right combination.
            for (int a = 0; a < DIGITS; a++) {
                for (int b = 0; b < DIGITS; b++) {

                    long leftCount = leftPairs[a][b];
                    long rightCount = rightPairs[a][b];

                    // Number of combinations for this digit pair.
                    answer = (answer +
                              leftCount * rightCount) % MOD;
                }
            }

            // ---------------------------------------------
            // STEP 3C: Add current character to the left.
            // ---------------------------------------------

            // Every previously encountered digit a can form
            // a new ordered pair (a, current).
            //
            // These pairs will be available when the middle
            // moves to a future position.
            for (int a = 0; a < DIGITS; a++) {
                leftPairs[a][current] += leftFreq[a];
            }

            // Finally, add the current character to the
            // left single-digit frequency.
            leftFreq[current]++;
        }

        return (int) answer;
    }
}

/*
TIME COMPLEXITY: O(n * 10 + n * 100)

1. Building rightFreq:
   O(n)

2. Building rightPairs:
   O(10 * n)
   For every character, we examine at most 10 previous
   digit frequencies.

3. Moving the middle:
   - Updating rightPairs: O(10) per character.
   - Counting matching pairs: O(100) per character.
   - Updating leftPairs: O(10) per character.

   Total: O(110 * n).

Since the digit alphabet is fixed at 10:

TIME COMPLEXITY = O(100 * n) = O(n)

SPACE COMPLEXITY: O(100)

We maintain:
- Two arrays of size 10.
- Two matrices of size 10 x 10.
- One temporary array of size 10.

All structures have fixed size independent of n.

Therefore, SPACE COMPLEXITY = O(1) auxiliary space.
*/

```

**One important indexing detail:** `rightPairs[a][b]` stores the actual left-to-right order `(a,b)` on the right. But a palindrome needs `(b,a)` on the right. Therefore, the multiplication in the optimal code must be:

```
answer = (answer +
          leftPairs[a][b] * rightPairs[b][a]) % MOD;
```

This reversal is essential.

## **5. Edge cases to watch out for**

| Input          | Expected output | Reason                                   |
| -------------- | --------------- | ---------------------------------------- |
| `"00000"`      | 1               | Exactly one way to select five positions |
| `"0000000"`    | 21              | \\(\binom{7}{5}=21\\)                    |
| `"12345"`      | 0               | No length-5 palindrome                   |
| `"9999900000"` | 2               | One all-9 and one all-0 palindrome       |
| `"103301"`     | 2               | Two valid index combinations             |
| `"1234"`       | 0               | Length is less than 5                    |

### **Important implementation considerations**

1. **Repeated digits:** Do not use sets. Different index combinations must be counted separately.
2. **Pair ordering:** `(a,b)` and `(b,a)` are different ordered pairs.
3. **Modulo:** Apply modulo during accumulation to prevent overflow.
4. **Use&#x20;**`long`**:** Pair-count multiplication must happen using `long`.
5. **Middle character:** It can be any digit, including a digit equal to the surrounding digits.

## **6. Interviewer follow-up questions**

**Q1. Why do we fix the middle character?**

Because every length-5 palindrome has exactly one middle character. Fixing it separates the problem into independent left and right pair selections.

**Q2. Why do we multiply pair frequencies?**

Because every valid left pair can combine with every matching right pair. These choices are independent, so multiplication gives the number of combinations.

**Q3. Why do we need two-dimensional arrays?**

A single frequency array only tells us how many occurrences of each digit exist. We need ordered pairs because the palindrome requires matching two-character sequences in reverse order.

**Q4. Why is the right pair indexed as&#x20;**`rightPairs[b][a]`**?**

For a left pair `(a,b)`, the right side must contain `(b,a)` in its original left-to-right order.

For example:

```
Left:       1 0
Middle:       3
Right:          0 1

Palindrome: 1 0 3 0 1
```

**Q5. Can we solve this using prefix and suffix DP?**

Yes. We can precompute pair frequencies for every prefix and suffix, then combine them at each middle index.

That approach takes:

- Time: \\(O(100n)\\)
- Space: \\(O(100n)\\)

The rolling-frequency solution achieves the same time complexity with \\(O(1)\\) auxiliary space.

**Q6. Why is the answer modulo&#x20;**\\(10^9+7\\)**?**

The number of valid subsequences can grow very quickly. Modulo arithmetic keeps the result within manageable bounds while preserving the required answer.

**Q7. Can we generalize this approach to palindromic subsequences of length 7?**

Yes.

A length-7 palindrome has this structure:

\\[ a\ b\ c\ d\ c\ b\ a \\]

We would maintain frequencies of ordered triples on the left and right, matching each left triple with its reverse on the right.

The same central-position decomposition applies, although maintaining triple frequencies requires more state.

## **7. Final interview takeaway**

The key pattern to remember is:

**When counting fixed-length odd palindromic subsequences, try fixing the middle element and matching the surrounding patterns.**

For this problem:

```
Palindrome = a b c b a

Left side  = ordered pair (a, b)
Right side = ordered pair (b, a)

Contribution =
leftPairs[a][b] * rightPairs[b][a]
```

| Approach                 | Time          | Auxiliary Space |
| ------------------------ | ------------- | --------------- |
| Brute force              | \\(O(n^5)\\)  | \\(O(1)\\)      |
| Prefix/suffix pair DP    | \\(O(100n)\\) | \\(O(100n)\\)   |
| Rolling pair frequencies | \\(O(100n)\\) | \\(O(1)\\)      |

**My recommendation:** Present the rolling pair-frequency solution in the interview. It demonstrates dynamic programming intuition, frequency counting, incremental state updates, and careful handling of ordered pairs.










































# **2484. Count Palindromic Subsequences — Understanding Both Memoization Approaches**

Both solutions use **Top-Down Dynamic Programming (Memoization)**, but they approach the problem from two very different directions.

1. **Approach 1: Pattern Matching DP** — Enumerate all possible palindrome patterns (`a b . b a`) and count how many times each pattern appears as a subsequence.
2. **Approach 2: Interval DP** — Count palindromic subsequences of a particular length inside a substring using its left and right boundaries.

Let's understand both approaches, including their recurrence relations, recursion trees, correctness, and complexity.

# **1. Approach 1: Top-Down DP using Pattern Matching**

## **1.1 Simplify the idea**

We know that every length-5 palindrome has this structure:

\\[ a \quad b \quad c \quad b \quad a \\]

Since the string contains only digits, there are:

- 10 possibilities for `a`.
- 10 possibilities for `b`.
- 10 possibilities for `c`.

However, `c` can be anything, so we don't need to enumerate it.

Therefore, there are only:

\\[ 10 \times 10 = 100 \\]

possible palindrome patterns.

For example:

```
a = 1, b = 0

Pattern = 1 0 . 0 1
```

Here, `.` means any character.

We can count how many times this pattern appears as a subsequence of the original string.

Repeat this for all 100 patterns and add the results.

**The important insight:** Instead of generating all possible subsequences, generate all possible palindrome patterns and count their occurrences.

## **1.2 Understand the recursive function**

Your recursive function is:

```
solveMemo(s, pattern, sIndex, pIndex, memo)
```

It answers:

> How many ways can I match the remaining pattern using the remaining characters of the string?

There are two pointers:

| Variable | Meaning                              |
| -------- | ------------------------------------ |
| `sIndex` | Current position in the input string |
| `pIndex` | Current position in the pattern      |

Consider:

```
s       = "103301"
pattern = "10.01"
```

Initially:

```
sIndex = 0
pIndex = 0
```

We are trying to match the first pattern character (`1`) using the input string.

At every position, we have two choices.

### **Choice 1: Skip the current string character**

We don't select the current character.

```
solveMemo(s, pattern, sIndex + 1, pIndex, memo);
```

Notice:

- `sIndex` increases.
- `pIndex` stays the same.

We move forward in the input string but still need to match the same pattern character.

### **Choice 2: Match the current character**

If the current input character matches the required pattern character, we select it.

```
solveMemo(s, pattern, sIndex + 1, pIndex + 1, memo);
```

Now both pointers increase.

For the wildcard `.` we can match any digit.

```
pattern[pIndex] == '.' ||
pattern[pIndex] == s.charAt(sIndex)
```

### **Visualizing the recursion**

Suppose:

```
s       = 1 0 3 3 0 1
pattern = 1 0 . 0 1
```

One valid selection is:

```
Input:      1 0 3 3 0 1
            | |   | | |
Pattern:    1 0 . 0 1
```

We select:

```
1 -> 0 -> 3 -> 0 -> 1
```

The recursion explores the possibility of selecting or skipping each character.

## **1.3 Derive the recurrence relation**

Define:

\\[ DP(i,j) \\]

as the number of ways to match `pattern[j...]` using `s[i...]`.

There are three possibilities.

**Base case 1: Entire pattern matched**

\\[ j = 5 \Rightarrow 1 \\]

Why 1?

We successfully selected all five pattern characters. We found one valid subsequence.

**Base case 2: Input string exhausted**

\\[ i = n \Rightarrow 0 \\]

Why?

We still have pattern characters to match, but no input characters remain.

**Recursive case:**

First, skip the current input character:

\\[ DP(i+1,j) \\]

Then, if the current character matches the required pattern character, select it:

\\[ DP(i+1,j+1) \\]

Therefore:

\\[ DP(i,j) = DP(i+1,j) + DP(i+1,j+1) \\]

The second term is included only when the characters match.

Complete recurrence:

\\[ DP(i,j) = \begin{cases} 1 & j=5\\\ 0 & i=n\\\ DP(i+1,j) + DP(i+1,j+1) & \text{if match}\\\ DP(i+1,j) & \text{otherwise} \end{cases} \\]

## **1.4 Understand memoization**

Without memoization, many recursive paths reach the same state:

```
(sIndex, pIndex)
```

For example, we might reach:

```
(3, 2)
```

through different combinations of skipped characters.

But the answer for `(3, 2)` is always the same.

So we cache it:

```
memo[sIndex][pIndex]
```

Each state is computed only once per pattern.

There are:

\\[ n \times 5 \\]

possible states.

Each state performs constant work.

Therefore:

\\[ O(5n) = O(n) \\]

per pattern.

Since there are 100 patterns:

\\[ O(100 \times 5n) = O(500n) \\]

The asymptotic complexity is \\(O(n)\\), because 100 and 5 are constants.

## **1.5 Complete code with detailed explanation**

Your implementation is logically correct for pattern matching, assuming the modulo constant is defined.

```

import java.util.Arrays;

class Solution {

    private static final int MOD = 1_000_000_007;

    public int countPalindromesMemo(String s) {

        if (s == null || s.length() < 5) {
            return 0;
        }

        long totalPalindromes = 0;

        // A palindrome of length 5 always looks like:
        //
        // a b . b a
        //
        // There are 10 possibilities for a and 10 for b.
        // Therefore, we have exactly 100 patterns.

        for (char a = '0'; a <= '9'; a++) {

            for (char b = '0'; b <= '9'; b++) {

                char[] pattern = {a, b, '.', b, a};

                // memo[i][j] represents the number of ways
                // to match pattern[j...] using s[i...].
                //
                // -1 means this state has not been computed.
                int[][] memo = new int[s.length()][5];

                for (int[] row : memo) {
                    Arrays.fill(row, -1);
                }

                // Count occurrences of this particular pattern.
                long ways = solveMemo(
                        s, pattern, 0, 0, memo
                );

                totalPalindromes =
                        (totalPalindromes + ways) % MOD;
            }
        }

        return (int) totalPalindromes;
    }

    private int solveMemo(
            String s,
            char[] pattern,
            int sIndex,
            int pIndex,
            int[][] memo) {

        // All five pattern characters have been matched.
        // We have found one valid subsequence.
        if (pIndex == 5) {
            return 1;
        }

        // Input exhausted before matching the complete pattern.
        if (sIndex == s.length()) {
            return 0;
        }

        // Reuse the previously computed result.
        if (memo[sIndex][pIndex] != -1) {
            return memo[sIndex][pIndex];
        }

        // OPTION 1: Skip the current input character.
        //
        // We advance in the string but do not advance
        // in the pattern because we haven't matched anything.
        long ways = solveMemo(
                s, pattern, sIndex + 1, pIndex, memo
        );

        // OPTION 2: Select the current input character.
        //
        // We can select it only if it matches the current
        // pattern character or the pattern character is '.'.
        if (pattern[pIndex] == '.' ||
            pattern[pIndex] == s.charAt(sIndex)) {

            ways += solveMemo(
                    s, pattern, sIndex + 1, pIndex + 1, memo
            );
        }

        // Apply modulo before storing the result.
        memo[sIndex][pIndex] = (int) (ways % MOD);

        return memo[sIndex][pIndex];
    }
}

/*
TIME COMPLEXITY:

For one pattern:
    Number of states = N * 5
    Work per state = O(1)

    O(5N)

Number of patterns:
    10 * 10 = 100

Total:
    O(100 * 5 * N) = O(N)

SPACE COMPLEXITY:

    Memoization array = O(5N)
    Recursion stack = O(N)

    Total auxiliary space = O(N).

IMPORTANT PRACTICAL LIMITATION:

Java recursion can cause StackOverflowError for N = 10,000.

Also, the memo array is initialized 100 times.

An iterative DP implementation avoids the recursion-stack
problem and can reuse the same DP array for all patterns.
*/

```

### **1.6 Important limitations of this approach**

There are two things I would point out during an interview.

**Limitation 1: Recursion depth**

The maximum recursion depth can reach approximately `n`.

With `n = 10,000`, Java can throw `StackOverflowError`.

Even though the theoretical complexity is good, the recursive implementation is not necessarily safe for the given constraints.

**Limitation 2: Repeated memo allocation**

You allocate:

```
int[][] memo = new int[s.length()][5];
```

inside the nested loops.

That means allocating and initializing 100 memoization arrays.

This is not asymptotically problematic, but it creates unnecessary allocation overhead.

# **2. Approach 2: Interval DP (Memoization)**

This approach is conceptually quite different.

Instead of fixing the palindrome pattern, we recursively examine a substring and ask:

> How many palindromic subsequences of length `k` can I construct from this substring?

This is a classic interval DP problem.

## **2.1 Understand the DP state**

Your state is:

```
memo[left][right][length]
```

It represents:

\\[ DP(left,right,length) \\]

Meaning:

**Number of palindromic subsequences of exactly&#x20;**`length`**&#x20;that can be formed from the substring&#x20;**`s[left...right]`**.**

Let's understand the parameters.

Consider:

```
s = "103301"
```

Suppose:

```
left   = 0
right  = 5
length = 5
```

We are asking:

```
How many length-5 palindromic subsequences
exist inside "103301"?
```

Now imagine reducing the substring by removing its boundaries.

```
1 0 3 3 0 1
^         ^
left     right
```

We have three possibilities:

1. Don't use the left character.
2. Don't use the right character.
3. Use both boundary characters.

The third possibility is possible only when the two boundary characters are equal.

This is the foundation of the recurrence.

## **2.2 Understand the base cases**

Your code has four base cases.

### **Base case 1: Not enough characters**

```
if (right - left + 1 < length) {
    return 0;
}
```

Suppose:

```
Substring = "103"
length = 5
```

We cannot construct a subsequence of length 5 from only 3 characters.

Therefore:

\\[ DP(left,right,length)=0 \\]

### **Base case 2: Length equals 1**

```
if (length == 1) {
    return right - left + 1;
}
```

A single character is always a palindrome.

For example:

```
Substring = "10330"
```

All possible length-1 subsequences are:

```
1
0
3
3
0
```

There are 5 ways to select one character.

Therefore:

\\[ DP(left,right,1)=right-left+1 \\]

Notice that we count index selections, not distinct character values.

For `"00000"`, there are five length-1 subsequences, not one.

### **Base case 3: Length equals 0**

```
if (length == 0) {
    return 1;
}
```

An empty subsequence is considered a palindrome.

There is exactly one way to select nothing:

```
{}
```

This base case is particularly important when we select both endpoints of a length-2 palindrome.

For example:

```
Substring = "11"
length = 2
```

Selecting both endpoints leaves an empty substring and requires a palindrome of length zero.

Therefore:

\\[ DP(left,right,0)=1 \\]

### **Base case 4: Empty interval**

```
if (left > right) {
    return 0;
}
```

There are no characters available.

For positive requested lengths, no subsequence can be constructed.

Your earlier `length == 0` check ensures the empty subsequence still returns 1 when appropriate.

## **2.3 The most important part: Deriving the recurrence**

This is where most of the understanding comes from.

Consider a substring:

```
s[left ... right]

       a b c b a
       ^       ^
      left   right
```

We want to count all palindromic subsequences of length `k`.

Let's divide all possible subsequences into four categories:

| Category | Uses left? | Uses right? |
| -------- | ---------- | ----------- |
| A        | No         | No          |
| B        | Yes        | No          |
| C        | No         | Yes         |
| D        | Yes        | Yes         |

We want to count A + B + C + D.

### **Step 1: Count subsequences that don't use the left endpoint**

```
solve(s, left + 1, right, length)
```

This counts:

```
A + C
```

Because we removed the left endpoint, the subsequence may use neither endpoint or only the right endpoint.

### **Step 2: Count subsequences that don't use the right endpoint**

```
solve(s, left, right - 1, length)
```

This counts:

```
A + B
```

Because we removed the right endpoint, the subsequence may use neither endpoint or only the left endpoint.

### **Step 3: Subtract the double-counted subsequences**

```
solve(s, left + 1, right - 1, length)
```

This counts:

```
A
```

These subsequences use neither endpoint.

They were counted twice:

- Once in Step 1.
- Once in Step 2.

Therefore, subtract them once.

Combining these three steps:

\\[ (A+C)+(A+B)-A \\]

\\[ =A+B+C \\]

In code:

```
long result =
        solve(s, left + 1, right, length)
        + solve(s, left, right - 1, length)
        - solve(s, left + 1, right - 1, length);
```

**Important:** This is inclusion-exclusion.

So far, we have counted all valid palindromic subsequences that do not use both endpoints.

We still need to count category D.

### **Step 4: Count subsequences that use BOTH endpoints**

A palindrome must have matching first and last characters.

Therefore:

```
if (s.charAt(left) == s.charAt(right))
```

If both endpoints are equal, we can select both.

Example:

```
a b c b a
^       ^
left   right
```

After selecting the two `a` characters:

```
a [ b c b ] a
```

We now need a palindrome of length `k - 2` from the inner substring.

Therefore:

\\[ DP(left+1,right-1,k-2) \\]

Add this to our result:

```
if (s.charAt(left) == s.charAt(right)) {

    result += solve(
            s,
            left + 1,
            right - 1,
            length - 2
    );
}
```

### **Final recurrence**

\\[ \boxed{ \begin{aligned} DP(l,r,k) =\\;&DP(l+1,r,k)\\\ &+DP(l,r-1,k)\\\ &-DP(l+1,r-1,k)\\\ &+\begin{cases} DP(l+1,r-1,k-2), & s[l]=s[r]\\\ 0, & s[l]\neq s[r] \end{cases} \end{aligned} } \\]

This recurrence is correct for counting index-distinct palindromic subsequences.

## **2.4 Visualize the recursion**

Let's use:

```
s = "103301"
```

We start with:

```
solve(0, 5, 5)
```

The first and last characters are both `1`.

So we have:

```
1 0 3 3 0 1
^         ^
```

Our recurrence is:

```
solve(1, 5, 5)
+ solve(0, 4, 5)
- solve(1, 4, 5)
+ solve(1, 4, 3)
```

The final term represents subsequences that use both outer `1`s.

We can now understand the recursive calls:

\#chatgpt-mermaid-\_r_5o3\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_5o3\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_5o3\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_5o3\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_5o3\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_5o3\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_5o3\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_5o3\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_5o3\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_5o3\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5o3\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5o3\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_5o3\_ p{margin:0;}#chatgpt-mermaid-\_r_5o3\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_5o3\_ .label text,#chatgpt-mermaid-\_r_5o3\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ .node rect,#chatgpt-mermaid-\_r_5o3\_ .node circle,#chatgpt-mermaid-\_r_5o3\_ .node ellipse,#chatgpt-mermaid-\_r_5o3\_ .node polygon,#chatgpt-mermaid-\_r_5o3\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .rough-node .label text,#chatgpt-mermaid-\_r_5o3\_ .node .label text,#chatgpt-mermaid-\_r_5o3\_ .image-shape .label,#chatgpt-mermaid-\_r_5o3\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_5o3\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .rough-node .label,#chatgpt-mermaid-\_r_5o3\_ .node .label,#chatgpt-mermaid-\_r_5o3\_ .image-shape .label,#chatgpt-mermaid-\_r_5o3\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_5o3\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_5o3\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5o3\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5o3\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_5o3\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_5o3\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_5o3\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_5o3\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_5o3\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_5o3\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_5o3\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_5o3\_ .icon-shape,#chatgpt-mermaid-\_r_5o3\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_5o3\_ .icon-shape p,#chatgpt-mermaid-\_r_5o3\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_5o3\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_5o3\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_5o3\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_5o3\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_5o3\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_5o3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_5o3\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_5o3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_5o3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5o3\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_5o3\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_5o3\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_5o3\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_5o3\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_5o3\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_5o3\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .node rect,#chatgpt-mermaid-\_r_5o3\_ .node circle,#chatgpt-mermaid-\_r_5o3\_ .node ellipse,#chatgpt-mermaid-\_r_5o3\_ .node polygon,#chatgpt-mermaid-\_r_5o3\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_5o3\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_5o3\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_5o3\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_5o3\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_5o3\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}solve(0,5,5)Skip left: solve(1,5,5)Skip right: solve(0,4,5)Subtract both skipped:solve(1,4,5)Use both endpoints:solve(1,4,3)Count inner length-3palindromes

The important distinction:

- The first three calls use inclusion-exclusion.
- The fourth call counts palindromes that explicitly use both endpoints.

This is how the recurrence avoids double-counting.

## **2.5 Understand memoization**

Your memoization structure is:

```
Long[][][] memo = new Long[n][n][6];
```

Why three dimensions?

Because the answer depends on three variables:

1. `left`
2. `right`
3. `length`

For example, these are different states:

```
solve(0, 5, 5)
solve(0, 5, 3)
solve(1, 5, 5)
solve(1, 4, 3)
```

Even if the substring is the same, asking for a palindrome of length 5 versus length 3 gives a different answer.

We cache every computed state:

```
if (memo[left][right][length] != null) {
    return memo[left][right][length];
}
```

This prevents recomputing the same interval.

## **2.6 Complete version of your interval DP**

Your recurrence is mathematically correct, but I would make two implementation changes:

- Apply modulo arithmetic to satisfy the problem requirement.
- Use `int` for the modulo-normalized result rather than storing arbitrary `Long` objects.

```

class Solution {

    private static final int MOD = 1_000_000_007;

    // memo[l][r][k]:
    // Number of index-distinct palindromic subsequences
    // of exactly length k in s[l...r].
    private int[][][] memo;

    public int countPalindromes(String s) {

        int n = s.length();

        // We only need lengths 0 through 5.
        memo = new int[n][n][6];

        // -1 indicates an uncomputed state.
        for (int[][] matrix : memo) {
            for (int[] row : matrix) {
                java.util.Arrays.fill(row, -1);
            }
        }

        return solve(s, 0, n - 1, 5);
    }

    private int solve(
            String s,
            int left,
            int right,
            int length) {

        // Not enough characters to select the required length.
        if (right - left + 1 < length) {
            return 0;
        }

        // Every single character is a palindrome.
        // Each index represents a separate subsequence.
        if (length == 1) {
            return right - left + 1;
        }

        // Exactly one way to select an empty subsequence.
        if (length == 0) {
            return 1;
        }

        // Return cached result if already calculated.
        if (memo[left][right][length] != -1) {
            return memo[left][right][length];
        }

        // CASE 1:
        // Skip left endpoint.
        long result = solve(
                s, left + 1, right, length
        );

        // CASE 2:
        // Skip right endpoint.
        result += solve(
                s, left, right - 1, length
        );

        // CASE 3:
        // Subtract subsequences that skip BOTH endpoints.
        // They were counted in both CASE 1 and CASE 2.
        result -= solve(
                s, left + 1, right - 1, length
        );

        // CASE 4:
        // Use both endpoints if they have the same digit.
        //
        // Selecting both endpoints contributes two characters
        // to the palindrome, so the inner palindrome needs
        // to have length - 2.
        if (s.charAt(left) == s.charAt(right)) {

            result += solve(
                    s,
                    left + 1,
                    right - 1,
                    length - 2
            );
        }

        // Normalize modulo because inclusion-exclusion
        // can make the intermediate result negative.
        result = (result % MOD + MOD) % MOD;

        memo[left][right][length] = (int) result;

        return memo[left][right][length];
    }
}

/*
TIME COMPLEXITY:

There are at most:

    N * N * 6

DP states.

Each state performs O(1) work.

Therefore:

    O(6 * N^2) = O(N^2)

SPACE COMPLEXITY:

Memoization:
    O(6 * N^2)

Recursion stack:
    O(N)

Total:
    O(N^2)

IMPORTANT:

This is a mathematically valid interval DP formulation,
but it is NOT practical for the problem's constraint N = 10,000.

The memo array alone contains 6 * N * N integer slots.

At N = 10,000, that means 600 million integer slots,
requiring approximately 2.4 GB just for the integer data,
excluding Java array-object overhead.

Use this approach to understand interval DP,
not as the recommended submission for this problem.
*/

```

## **2.7 Important issue with your original interval DP code**

Your original code uses:

```
private Long[][][] memo;
```

This is particularly expensive.

`Long` is an object reference, not a primitive `long`.

You are allocating:

```
new Long[n][n][6]
```

At \\(n=10,000\\), this creates a huge number of array references and nested array objects.

Even if many states are never visited, the entire three-dimensional structure is allocated upfront.

Also, the original implementation does not apply modulo. Although the total number of length-5 index combinations fits in a Java `long` for the given maximum `n`, the problem explicitly requires modulo \\(10^9+7\\).

The revised version addresses modulo handling, but **it does not solve the quadratic memory problem**.

# **3. Compare Both Approaches**

This is an important interview discussion because both solutions use memoization, but their DP states represent completely different things.

| Aspect                      | Pattern Matching DP                   | Interval DP                               |
| --------------------------- | ------------------------------------- | ----------------------------------------- |
| State                       | `dp[sIndex][pIndex]`                  | `dp[left][right][length]`                 |
| Main idea                   | Match a predefined palindrome pattern | Construct a palindrome inside an interval |
| Number of patterns          | 100                                   | No explicit pattern enumeration           |
| Transitions                 | Skip or match                         | Skip left, skip right, use both           |
| Memo states                 | \\(100 \times 5n\\) across patterns   | Up to \\(6n^2\\)                          |
| Time                        | \\(O(100n)\\)                         | \\(O(n^2)\\)                              |
| Space                       | \\(O(n)\\) per pattern                | \\(O(n^2)\\)                              |
| Practical for \\(n=10^4\\)? | Better, but recursive stack risk      | No                                        |

## **4. How are these approaches related to the optimal solution?**

There is a common underlying idea.

All three approaches exploit the palindrome structure:

\\[ a \quad b \quad c \quad b \quad a \\]

But they decompose the problem differently.

**Pattern matching:**

```
Generate:
    00000
    01010
    02020
    ...
    99999

Count occurrences of each pattern.
```

**Interval DP:**

```
Take the entire substring.

Either:
    Skip left
    Skip right
    Use both endpoints (if equal)
```

**Rolling pair-frequency approach:**

```
Fix the middle character.

Count:
    leftPairs[a][b]
    rightPairs[b][a]

Contribution:
    leftPairs[a][b] * rightPairs[b][a]
```

The rolling pair-frequency approach is better because it directly counts all 100 possible pair combinations at each middle position without recursion or storing results for every substring.

# **5. Interviewer follow-up questions**

### **Q1. Why does Pattern Matching DP have only 100 patterns?**

Because the palindrome structure is:

\\[ a\ b\ c\ b\ a \\]

Only `a` and `b` need to be specified. The middle character `c` can be any digit.

Therefore:

\\[ 10 \times 10 = 100 \\]

### **Q2. Why do we use&#x20;**`.`**&#x20;in the pattern?**

It represents a wildcard.

For example:

```
Pattern = 1 0 . 0 1
```

The third character can match any digit.

This allows us to count all possible middle characters without generating separate patterns for them.

### **Q3. Why does Pattern Matching DP use two pointers?**

Because we are matching two sequences:

- The original string.
- The required palindrome pattern.

`sIndex` tracks the input string, while `pIndex` tracks the pattern.

### **Q4. Why does Interval DP subtract the inner interval?**

Because subsequences that exclude both endpoints are counted twice when we independently skip the left and right endpoints.

Inclusion-exclusion removes that duplication.

### **Q5. Why do we need&#x20;**`length`**&#x20;in the Interval DP state?**

The same substring can contain different numbers of palindromic subsequences depending on the required length.

For example:

```
solve(0, 5, 5)
solve(0, 5, 3)
```

These are different problems, so they need different memoization entries.

### **Q6. Is the Interval DP recurrence valid for counting distinct palindrome strings?**

Not directly.

It counts subsequences formed by different index selections. If two different selections produce the same string, both are counted.

That is exactly what this LeetCode problem requires.

### **Q7. Which approach would you choose in an interview?**

I would explain Pattern Matching DP first because it is relatively intuitive and demonstrates how to convert a fixed structural pattern into a subsequence-counting problem.

Then I would discuss rolling pair frequencies as the optimal solution.

I would also explain Interval DP as an alternative recurrence, while explicitly pointing out its quadratic memory requirement.

# **6. Final recommendation**

My ranking for this problem:

| Approach                     | Recommendation                                        |
| ---------------------------- | ----------------------------------------------------- |
| Pattern Matching Memoization | Good conceptual solution                              |
| Interval Memoization         | Useful for learning interval DP, but impractical here |
| Rolling Pair Frequencies     | Best solution for submission                          |

**Three important patterns to remember:**

1. **Fixed pattern + subsequence counting:** When the alphabet is small and the target pattern has a fixed structure, enumerate patterns and use DP.
2. **Interval DP + inclusion-exclusion:** When a problem asks about subsequences inside a substring, consider skipping the left endpoint, skipping the right endpoint, and handling the case where both endpoints are selected.
3. **Fix the middle + pair frequencies:** When counting odd-length palindromes, fixing the middle can transform the problem into matching two smaller structures.

For LeetCode 2484, I would ultimately submit the **rolling pair-frequency solution**, which achieves \\(O(n)\\) time and \\(O(1)\\) auxiliary space.
