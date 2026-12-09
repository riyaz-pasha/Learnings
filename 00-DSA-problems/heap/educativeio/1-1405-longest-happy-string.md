# **1405. Longest Happy String — Medium**

**Pattern: Greedy + Max Heap (PriorityQueue)**

The key idea is: **Always try to use the character that has the highest remaining frequency, but never allow three consecutive occurrences of the same character.**

Let's understand why this greedy strategy works and how to implement it in Java 24.

## **0. Simplify the problem**

You are given three characters:

- `'a'` available `a` times.
- `'b'` available `b` times.
- `'c'` available `c` times.

You need to construct the **longest possible string** using these characters.

There are two restrictions:

1. You cannot use any character more than its available frequency.
2. You cannot have three consecutive identical characters.

For example:

```
a = 1, b = 1, c = 7

Available:
a a
b b
c c c c c c c
```

We can construct:

```
ccaccbcc
```

Check:

- `c` appears 5 times (available 7).
- `a` appears 1 time (available 1).
- `b` appears 1 time (available 1).
- No three consecutive identical characters.

We cannot simply use all seven `c` characters because that would produce `ccccccc`, which violates the rule.

**Our objective:** Use as many characters as possible without violating the restrictions.

## **1. Clarifying questions to ask the interviewer**

| Question                                     | Why ask?                                                                                                   |
| -------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| Can we return any valid longest string?      | We don't need to generate a specific arrangement.                                                          |
| Can any frequency be zero?                   | We must handle unavailable characters.                                                                     |
| Is an empty string valid?                    | If all frequencies are zero, the answer would be empty, although the constraints guarantee a positive sum. |
| Do we need to use every available character? | No. We can leave characters unused if necessary.                                                           |
| Are the frequencies bounded?                 | The constraints say each frequency is at most 100, so a simple heap is sufficient.                         |

## **2. Core intuition — Greedy + Max Heap**

### **Step 1: Why should we prioritize the character with the highest frequency?**

Suppose:

```
a = 7
b = 1
c = 0
```

We have:

```
aaaaaaa
```

We need to construct the longest happy string.

A valid answer is:

```
aabaa
```

Why?

We use:

```
aa + b + aa
```

We use four `a` characters and one `b` character.

The remaining three `a` characters cannot be added because doing so would create three consecutive `a` characters.

Notice something important:

We should prioritize the character with the highest remaining frequency because it is the character most likely to become difficult to accommodate later.

This is the greedy intuition.

### **Step 2: Why do we need a Max Heap?**

Imagine:

```
a = 5
b = 3
c = 2
```

Initially:

```
a: 5
b: 3
c: 2
```

We want to repeatedly select the character with the highest remaining frequency.

A Max Heap gives us exactly that.

```
              a: 5
             /    \
          b: 3    c: 2
```

After selecting a character, we decrement its frequency and insert it back if it still has remaining occurrences.

This allows us to dynamically select the most frequent available character.

### **Step 3: What happens when the most frequent character cannot be used?**

This is the most important part.

Suppose our current string is:

```
aa
```

And our remaining frequencies are:

```
a: 5
b: 3
c: 2
```

The most frequent character is `a`.

But appending another `a` produces:

```
aaa
```

That is invalid.

What should we do?

**Temporarily skip&#x20;**`a`**&#x20;and select the second-most frequent character.**

So we append `b`:

```
aab
```

Now we can safely append `a` again:

```
aaba
```

This is why we need access to the second-highest frequency.

### **Step 4: Complete greedy strategy**

Our algorithm follows these rules:

1. Put all characters with positive frequencies into a Max Heap.
2. Extract the character with the highest frequency.
3. Check whether appending it creates three consecutive identical characters.
4. If not, append it and decrease its frequency.
5. If it would create three consecutive identical characters:
   - Temporarily extract the second-highest frequency character.
   - Append that character instead.
   - Put the first character back into the heap.
6. Repeat until no valid character can be appended.

### **Visual flow**

\#chatgpt-mermaid-\_r_bhm\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_bhm\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_bhm\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_bhm\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_bhm\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_bhm\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_bhm\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_bhm\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_bhm\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_bhm\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_bhm\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_bhm\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_bhm\_ p{margin:0;}#chatgpt-mermaid-\_r_bhm\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_bhm\_ .label text,#chatgpt-mermaid-\_r_bhm\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ .node rect,#chatgpt-mermaid-\_r_bhm\_ .node circle,#chatgpt-mermaid-\_r_bhm\_ .node ellipse,#chatgpt-mermaid-\_r_bhm\_ .node polygon,#chatgpt-mermaid-\_r_bhm\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .rough-node .label text,#chatgpt-mermaid-\_r_bhm\_ .node .label text,#chatgpt-mermaid-\_r_bhm\_ .image-shape .label,#chatgpt-mermaid-\_r_bhm\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_bhm\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .rough-node .label,#chatgpt-mermaid-\_r_bhm\_ .node .label,#chatgpt-mermaid-\_r_bhm\_ .image-shape .label,#chatgpt-mermaid-\_r_bhm\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_bhm\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_bhm\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_bhm\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_bhm\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_bhm\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_bhm\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_bhm\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_bhm\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_bhm\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_bhm\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_bhm\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_bhm\_ .icon-shape,#chatgpt-mermaid-\_r_bhm\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_bhm\_ .icon-shape p,#chatgpt-mermaid-\_r_bhm\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_bhm\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_bhm\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_bhm\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_bhm\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_bhm\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_bhm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_bhm\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_bhm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_bhm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_bhm\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_bhm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_bhm\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_bhm\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_bhm\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_bhm\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_bhm\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .node rect,#chatgpt-mermaid-\_r_bhm\_ .node circle,#chatgpt-mermaid-\_r_bhm\_ .node ellipse,#chatgpt-mermaid-\_r_bhm\_ .node polygon,#chatgpt-mermaid-\_r_bhm\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_bhm\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_bhm\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_bhm\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_bhm\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_bhm\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Initialize Max HeapExtract highest frequencycharacterWould it create threeconsecutive identicalcharacters?Append character anddecrement frequencyIs another characteravailable?StopExtract second highestcharacterAppend second characterReinsert first characterHeap has elements?Return resultNoYesNoYesYesNo

## **3. Edge cases**

| Input `(a, b, c)` | Expected output              | Reason                                               |
| ----------------- | ---------------------------- | ---------------------------------------------------- |
| `(0, 0, 0)`       | `""`                         | No characters available (outside given constraints). |
| `(1, 0, 0)`       | `"a"`                        | Only one character.                                  |
| `(2, 0, 0)`       | `"aa"`                       | Two consecutive characters are allowed.              |
| `(3, 0, 0)`       | `"aa"`                       | Third character would violate the rule.              |
| `(7, 1, 0)`       | `"aabaa"`                    | Use `b` to separate groups of `a`.                   |
| `(1, 1, 7)`       | `"ccaccbcc"`                 | Other characters help separate `c`.                  |
| `(3, 3, 3)`       | Any valid string of length 9 | Frequencies are balanced.                            |

# **4. All possible solutions**

## **Approach 1: Brute Force — Backtracking**

### **Intuition**

Try every possible character at every position.

At each step:

1. Try appending `a` if available and valid.
2. Try appending `b` if available and valid.
3. Try appending `c` if available and valid.
4. Recursively explore all possibilities.
5. Keep track of the longest string found.

We backtrack because we want to explore all possible arrangements.

### **Java 24 implementation**

```java

class Solution {

    private String best = "";

    public String longestDiverseString(int a, int b, int c) {

        backtrack(a, b, c, new StringBuilder());

        return best;
    }

    private void backtrack(
            int a,
            int b,
            int c,
            StringBuilder current) {

        /*
         * WHY:
         * Every valid string we construct is a potential answer.
         * Keep the longest one encountered so far.
         */
        if (current.length() > best.length()) {
            best = current.toString();
        }

        /*
         * WHY:
         * Try all three possible characters.
         * We only append a character if:
         * 1. Its remaining frequency is positive.
         * 2. It does not create three consecutive identical characters.
         */

        // Try 'a'.
        if (a > 0 && canAppend(current, 'a')) {

            current.append('a');

            backtrack(a - 1, b, c, current);

            // Undo our decision to explore other possibilities.
            current.deleteCharAt(current.length() - 1);
        }

        // Try 'b'.
        if (b > 0 && canAppend(current, 'b')) {

            current.append('b');

            backtrack(a, b - 1, c, current);

            current.deleteCharAt(current.length() - 1);
        }

        // Try 'c'.
        if (c > 0 && canAppend(current, 'c')) {

            current.append('c');

            backtrack(a, b, c - 1, current);

            current.deleteCharAt(current.length() - 1);
        }
    }

    private boolean canAppend(StringBuilder current, char ch) {

        int n = current.length();

        /*
         * WHY:
         * Appending ch creates three consecutive identical
         * characters only if the last two characters are also ch.
         */
        return n < 2
                || current.charAt(n - 1) != ch
                || current.charAt(n - 2) != ch;
    }
}

```

### **Complexity analysis**

Let:

\\[ N = a+b+c \\]

- **Time:** Exponential, \\(O(3^N \cdot N)\\) as a loose upper bound. Each recursion level can branch into three choices, and copying the best string costs up to \\(O(N)\\).
- **Space:** \\(O(N)\\) recursion depth and current string, excluding the stored answer.

This approach is useful for understanding the problem but inefficient for larger inputs.

## **Approach 2: Greedy — Three Variables (No Heap)**

### **Intuition**

Since there are exactly three possible characters, we don't necessarily need a PriorityQueue.

We can manually identify the character with the highest remaining frequency.

At every iteration:

1. Find the character with the highest frequency.
2. If it can be appended, append it.
3. Otherwise, choose the character with the second-highest frequency.
4. Stop if neither can be appended.

The key observation is that we only have three candidates, so finding the maximum takes constant time.

### **Java 24 implementation**

```java

class Solution {

    public String longestDiverseString(int a, int b, int c) {

        StringBuilder result = new StringBuilder();

        /*
         * WHY:
         * There are only three possible characters.
         * We can directly compare their remaining frequencies
         * instead of maintaining a PriorityQueue.
         */

        while (true) {

            // Determine whether the last two characters are identical.
            int n = result.length();

            char last = n >= 1 ? result.charAt(n - 1) : '#';
            char secondLast = n >= 2 ? result.charAt(n - 2) : '#';

            /*
             * WHY:
             * Select the character with the maximum remaining count
             * among characters that can currently be appended.
             */

            char selected = '#';
            int maxFrequency = -1;

            // Check whether 'a' can be appended.
            if (a > 0 && !(last == 'a' && secondLast == 'a')
                    && a > maxFrequency) {

                selected = 'a';
                maxFrequency = a;
            }

            // Check whether 'b' can be appended.
            if (b > 0 && !(last == 'b' && secondLast == 'b')
                    && b > maxFrequency) {

                selected = 'b';
                maxFrequency = b;
            }

            // Check whether 'c' can be appended.
            if (c > 0 && !(last == 'c' && secondLast == 'c')
                    && c > maxFrequency) {

                selected = 'c';
                maxFrequency = c;
            }

            /*
             * WHY:
             * No character can be appended.
             * Either all frequencies are exhausted or every remaining
             * character would violate the happy-string condition.
             */
            if (selected == '#') {
                break;
            }

            // Append the selected character and consume one occurrence.
            result.append(selected);

            switch (selected) {
                case 'a' -> a--;
                case 'b' -> b--;
                case 'c' -> c--;
            }
        }

        return result.toString();
    }
}

```

### **Complexity analysis**

Let \\(N=a+b+c\\).

- **Time:** \\(O(N)\\). At most \\(N\\) characters are appended, and each iteration performs three constant-time comparisons.
- **Space:** \\(O(N)\\) for the resulting string. Auxiliary space is \\(O(1)\\).

This is an optimal approach for this specific problem.

## **Approach 3: Greedy + Max Heap (PriorityQueue) — Recommended**

This is the most generalizable solution and the approach I would recommend explaining in an interview.

### **Intuition**

We need two things:

1. Quickly retrieve the character with the highest remaining frequency.
2. Access the second-highest frequency when the most frequent character cannot be used.

A Max Heap provides both.

We represent each character and its remaining frequency using a record.

### **Step-by-step example**

Input:

```
a = 1, b = 1, c = 7
```

Initial heap:

```
c:7
b:1
a:1
```

Let's build the answer.

| Step | Selected | Remaining heap (frequencies) | Result   |
| ---- | -------- | ---------------------------- | -------- |
| 1    | c        | c:6, b:1, a:1                | c        |
| 2    | c        | c:5, b:1, a:1                | cc       |
| 3    | a        | c:5, b:1                     | cca      |
| 4    | c        | c:4, b:1                     | ccac     |
| 5    | c        | c:3, b:1                     | ccacc    |
| 6    | b        | c:3                          | ccaccb   |
| 7    | c        | c:2                          | ccaccbc  |
| 8    | c        | c:1                          | ccaccbcc |

Final answer:

```
ccaccbcc
```

Notice what happens at step 3 and step 6:

- After `cc`, we cannot append another `c`, so we choose `a`.
- After `ccacc`, we cannot append another `c`, so we choose `b`.

This is exactly why we temporarily skip the most frequent character.

### **Java 24 implementation**

```java

import java.util.PriorityQueue;

class Solution {

    /*
     * WHY use a record?
     *
     * Each heap entry represents:
     * - ch: the character.
     * - count: its remaining frequency.
     *
     * Records provide a concise immutable data carrier.
     */
    private record Entry(char ch, int count) {}

    public String longestDiverseString(int a, int b, int c) {

        /*
         * WHY PriorityQueue?
         *
         * Java PriorityQueue is a Min Heap by default.
         *
         * We reverse the comparison so that the entry with
         * the highest frequency appears first.
         *
         * Tie-breaking by character is optional. It simply
         * makes the ordering deterministic.
         */
        PriorityQueue<Entry> maxHeap = new PriorityQueue<>(
                (x, y) -> {
                    int byFrequency = Integer.compare(y.count(), x.count());

                    if (byFrequency != 0) {
                        return byFrequency;
                    }

                    return Character.compare(x.ch(), y.ch());
                }
        );

        /*
         * WHY insert only positive frequencies?
         *
         * A character with zero remaining occurrences can never
         * contribute to the answer.
         */
        if (a > 0) maxHeap.offer(new Entry('a', a));
        if (b > 0) maxHeap.offer(new Entry('b', b));
        if (c > 0) maxHeap.offer(new Entry('c', c));

        StringBuilder result = new StringBuilder();

        while (!maxHeap.isEmpty()) {

            /*
             * STEP 1:
             * Extract the character having the highest frequency.
             */
            Entry first = maxHeap.poll();

            /*
             * STEP 2:
             * Check whether appending this character would create
             * three consecutive identical characters.
             */
            int n = result.length();

            boolean wouldCreateTriple =
                    n >= 2
                    && result.charAt(n - 1) == first.ch()
                    && result.charAt(n - 2) == first.ch();

            if (wouldCreateTriple) {

                /*
                 * STEP 3:
                 * The most frequent character cannot be used now.
                 *
                 * Temporarily skip it and select the second-most
                 * frequent character.
                 */
                if (maxHeap.isEmpty()) {

                    /*
                     * No alternative character exists.
                     *
                     * The remaining characters cannot be appended
                     * without violating the happy-string condition.
                     */
                    break;
                }

                Entry second = maxHeap.poll();

                // Append the second-most frequent character.
                result.append(second.ch());

                // One occurrence of this character has been consumed.
                int remainingSecond = second.count() - 1;

                /*
                 * Reinsert the first character because we skipped it,
                 * not because we consumed it.
                 */
                maxHeap.offer(first);

                /*
                 * Reinsert the second character only if occurrences
                 * are still available.
                 */
                if (remainingSecond > 0) {
                    maxHeap.offer(
                            new Entry(second.ch(), remainingSecond)
                    );
                }

            } else {

                /*
                 * STEP 4:
                 * The most frequent character is safe to append.
                 */
                result.append(first.ch());

                // Consume one occurrence.
                int remainingFirst = first.count() - 1;

                /*
                 * Reinsert only when there are remaining occurrences.
                 */
                if (remainingFirst > 0) {
                    maxHeap.offer(
                            new Entry(first.ch(), remainingFirst)
                    );
                }
            }
        }

        return result.toString();
    }
}

```

### **Complexity analysis**

Let:

\\[ N=a+b+c \\]

Let \\(K\\) represent the number of distinct characters.

Here:

\\[ K \leq 3 \\]

**Time complexity:**

- Heap initialization: \\(O(K\log K)\\).
- Each iteration appends exactly one character.
- At most \\(N\\) iterations are performed.
- Each iteration performs at most two heap removals and two heap insertions.
- Each heap operation costs \\(O(\log K)\\).

Therefore:

\\[ O(K\log K+N\log K) \\]

Since \\(K=3\\) is constant:

\\[ \boxed{O(N)} \\]

**Space complexity:**

- PriorityQueue: \\(O(K)\\).
- StringBuilder: \\(O(N)\\).
- Each record occupies constant space.

Total:

\\[ \boxed{O(N)} \\]

The auxiliary space excluding the output is \\(O(K)=O(1)\\).

# **5. Why is the greedy algorithm optimal?**

This is an important interview discussion.

We need to understand why selecting the most frequent character whenever possible doesn't cause us to lose a longer answer.

Consider the following situation:

```
Remaining frequencies:

a = 5
b = 3
c = 2

Current result = "aa"
```

We cannot append `a`, so we append `b`.

Why is that a good decision?

Because:

1. `a` is currently blocked by the consecutive-character restriction.
2. `b` is available and can be safely appended.
3. Using `b` breaks the consecutive `a` sequence.
4. This allows us to use `a` again in subsequent positions.

We are not wasting a character. We are using an alternative character to make the most frequent character available again.

The important greedy principle is:

**Never waste an available position by stopping if another character can legally be appended.**

The heap approach follows this principle.

For a formal optimality argument, consider an optimal solution extending the current prefix. If the most frequent character is legal, we can move its next occurrence to the current position without making the remaining suffix infeasible: removing that occurrence from its later position only relaxes the restriction on consecutive characters. If it is illegal, the current prefix determines that the next character must be different, and choosing the most frequent available alternative preserves the same exchange argument.

Thus, choosing the most frequent legal character is safe.

# **6. Interview follow-up questions and answers**

### **Q1. Why can't we always append the character with the highest frequency?**

Because it might create three consecutive identical characters.

Example:

```
Current = "aa"

Remaining:
a = 5
b = 2
c = 1
```

Appending `a` produces `"aaa"`.

We must select another character.

### **Q2. Why do we need the second-highest frequency character?**

When the most frequent character is blocked, we need an alternative.

A Max Heap allows us to retrieve that alternative efficiently.

### **Q3. Can we solve this without a PriorityQueue?**

Yes.

Since there are exactly three possible characters, we can manually compare their frequencies in every iteration.

That solution takes \\(O(N)\\) time and \\(O(1)\\) auxiliary space.

### **Q4. What happens if only one character remains?**

Suppose:

```
Current = "aa"

Remaining:
a = 4
b = 0
c = 0
```

We cannot append anything else.

The algorithm stops and returns `"aa"`.

### **Q5. Can we use a Min Heap?**

Yes, but we would need to reverse the comparison or store negative frequencies.

A Max Heap is more intuitive because we want the largest frequency first.

### **Q6. What if there are K different characters instead of three?**

The same greedy strategy works.

Use a Max Heap containing all available characters.

Each iteration:

- Extract the most frequent character.
- If it is blocked, use the next-most frequent character.
- Reinsert characters whose frequencies remain positive.

The complexity becomes:

\\[ O(N\log K) \\]

### **Q7. What is the difference between the greedy and brute-force approaches?**

| Brute Force                                              | Greedy                                                    |
| -------------------------------------------------------- | --------------------------------------------------------- |
| Explores all possible arrangements                       | Makes a locally optimal choice                            |
| Uses recursion and backtracking                          | Uses a heap or frequency comparisons                      |
| Exponential time                                         | Linear time for three characters                          |
| Guarantees finding the longest through exhaustive search | Produces a longest valid string through the greedy choice |

# **7. Which solution should you present in an interview?**

| Approach                    | Time             | Auxiliary Space | Recommendation              |
| --------------------------- | ---------------- | --------------- | --------------------------- |
| Backtracking                | Exponential      | \\(O(N)\\)      | Understand the problem      |
| Greedy with three variables | \\(O(N)\\)       | \\(O(1)\\)      | Best for this exact problem |
| Greedy with Max Heap        | \\(O(N\log K)\\) | \\(O(K)\\)      | Best for generalization     |

**My recommendation:**

Present the Max Heap solution first if the interviewer is interested in reusable greedy patterns.

It demonstrates:

- Greedy decision-making.
- PriorityQueue usage.
- Frequency management.
- Handling temporarily unavailable choices.
- Generalization to K different characters.

Then mention that because this problem has only three characters, we can eliminate the heap and achieve \\(O(N)\\) time with \\(O(1)\\) auxiliary space.

## **8. The one mental model to remember**

Think of this problem as a scheduling problem.

You have three tasks:

```
A: 7 occurrences
B: 1 occurrence
C: 0 occurrences
```

You want to schedule as many tasks as possible, but you cannot schedule the same task three times consecutively.

Your strategy:

1. Schedule the task with the highest remaining frequency.
2. If that task is temporarily forbidden, schedule the next-highest task.
3. Once the restriction is removed, return to the previously blocked task.
4. Stop only when no task can legally be scheduled.

**Remember this sentence:**

> Always pick the most frequent character that is currently legal to use. If the most frequent character is blocked, temporarily use the second most frequent character.

That is the entire greedy intuition behind **Longest Happy String**.
