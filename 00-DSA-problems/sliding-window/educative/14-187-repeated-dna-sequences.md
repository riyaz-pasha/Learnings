# **187. Repeated DNA Sequences**

**Difficulty:** Medium\
**Pattern:** Sliding Window + Hashing + Bit Manipulation (Rolling Hash)

## **0. Understand the problem in simple terms**

We are given a string containing only four possible characters:

- `A`
- `C`
- `G`
- `T`

We need to find every substring of **exactly 10 characters** that appears more than once.

For example:

```
s = "AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT"
```

Consider all possible substrings of length 10:

```
AAAAACCCCC
AAAACCCCCA
AAACCCCCAA
AACCCCCAAA
ACCCCCAAAA
CCCCCAAAAA
...
```

If a particular 10-character substring appears multiple times, we add it to the answer.

Output:

```
["AAAAACCCCC", "CCCCCAAAAA"]
```

**Important observations:**

1. The window size is always fixed at 10.
2. We need to identify duplicate windows.
3. The alphabet contains only four characters.
4. String length can be up to \\(10^5\\), so generating substrings and comparing them repeatedly is not ideal.

This problem is an excellent application of **fixed-size sliding window + frequency tracking + bit manipulation**.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Is the window size always exactly 10?**

   The problem specifies 10, so we can optimize specifically for this size.
2. **Can the answer contain duplicates?**

   Usually, each repeated sequence should appear only once in the answer.
3. **Does the order of the answer matter?**

   No. The problem explicitly allows any order.
4. **Can we assume the input contains only A, C, G, and T?**

   Yes, according to the constraints. This allows us to represent each character using just 2 bits.

These assumptions help us choose an efficient representation.

## **2. Core intuition: Sliding Window + Hashing**

Let's first understand the simplest optimal mental model.

We have a window of size 10.

We slide this window one character at a time.

For every window:

- If we have never seen it, record it.
- If we have seen it before, add it to the answer.

We can use two sets:

- `seen`: sequences encountered at least once.
- `repeated`: sequences already identified as duplicates.

### **Example walkthrough**

Consider:

```
s = "AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT"
```

The first few windows are:

```
AAAAACCCCC
AAAACCCCCA
AAACCCCCAA
AACCCCCAAA
ACCCCCAAAA
CCCCCAAAAA
...
```

Suppose we encounter:

```
AAAAACCCCC
```

First occurrence:

```
seen = {"AAAAACCCCC"}
repeated = {}
```

When we encounter it again:

```
seen = {"AAAAACCCCC"}
repeated = {"AAAAACCCCC"}
```

We add it to the answer.

If we encounter it a third time, we do not add it again because `repeated` already contains it.

### **Why use two sets?**

Because we want each repeated sequence in the answer exactly once, regardless of how many times it occurs.

## **3. Solutions from brute force to optimal**

### **Approach 1: Brute Force with Frequency Map**

**Idea:** Generate every substring of length 10 and store its frequency in a HashMap.

```java
import java.util.*;

class Solution {

    public List<String> findRepeatedDnaSequences(String s) {

        List<String> result = new ArrayList<>();

        // A sequence is a key, and its occurrence count is the value.
        Map<String, Integer> frequency = new HashMap<>();

        // Every valid starting position of a substring of length 10.
        for (int i = 0; i <= s.length() - 10; i++) {

            // Extract the current substring.
            String window = s.substring(i, i + 10);

            // Increase the frequency of this sequence.
            int count = frequency.getOrDefault(window, 0) + 1;

            frequency.put(window, count);

            // Add the sequence only when its frequency becomes exactly 2.
            // This guarantees that every repeated sequence is added once.
            if (count == 2) {
                result.add(window);
            }
        }

        return result;
    }
}
```

**Complexity analysis:**

Let:

- \\(n\\) = length of the input string.
- \\(L = 10\\) = fixed window length.
- Time Complexity: \\(O(n \times L)\\) in the general case because extracting and hashing each substring can take \\(O(L)\\).
- Space Complexity: \\(O(n \times L)\\) in the general case because the map stores distinct substring keys.

Since \\(L=10\\) is constant:

- Time: \\(O(n)\\)
- Auxiliary space: \\(O(n)\\)

**Interview observation:** This is already efficient enough for the given constraints. However, we can exploit the DNA alphabet to reduce memory usage and avoid creating substring objects.

### **Approach 2: Sliding Window + Two HashSets**

Instead of maintaining frequencies, use two sets.

```java
import java.util.*;

class Solution {

    public List<String> findRepeatedDnaSequences(String s) {

        List<String> result = new ArrayList<>();

        // Stores sequences encountered at least once.
        Set<String> seen = new HashSet<>();

        // Stores sequences already identified as repeated.
        Set<String> repeated = new HashSet<>();

        // A fixed-size sliding window of length 10.
        for (int i = 0; i <= s.length() - 10; i++) {

            // Extract the current window.
            String window = s.substring(i, i + 10);

            /*
             * seen.add(window) returns:
             *
             * true  -> This is the first occurrence.
             * false -> This sequence was already encountered.
             *
             * We add the sequence to repeated to ensure that
             * it appears only once in the final answer.
             */
            if (!seen.add(window)) {

                // Only add to the result if this is the first time
                // we have identified this sequence as repeated.
                if (repeated.add(window)) {
                    result.add(window);
                }
            }
        }

        return result;
    }
}
```

**Complexity analysis:**

- Time Complexity: \\(O(n \times L)\\), or \\(O(n)\\) because \\(L=10\\).
- Space Complexity: \\(O(n \times L)\\), or \\(O(n)\\) because \\(L=10\\).

This approach is clean and interview-friendly.

But there is an even more interesting optimization.

## **4. Optimal Approach: Sliding Window + Bit Manipulation**

This is the most interesting part of the problem.

### **Step 1: Observe the DNA alphabet**

We only have four possible characters:

```
A, C, G, T
```

Four possibilities can be represented using exactly 2 bits.

| Character | Binary | Decimal |
| --------- | ------ | ------- |
| A         | 00     | 0       |
| C         | 01     | 1       |
| G         | 10     | 2       |
| T         | 11     | 3       |

This means:

**Each DNA character requires only 2 bits.**

A sequence of 10 characters requires:

\\[ 10 \times 2 = 20 \text{ bits} \\]

Java's `int` contains 32 bits.

Therefore, we can represent an entire 10-character DNA sequence using a single integer!

Instead of storing:

```
"AAAAACCCCC"
```

We store its 20-bit encoded representation.

This avoids creating a new String for every sliding window.

### **Step 2: Understand the rolling encoding**

Let's say our current encoded window is:

```
AAAAACCCCC
```

Each character contributes 2 bits.

When we slide the window:

```
AAAAACCCCC
     ↓
AAAACCCCCA
```

We need to:

1. Shift the existing encoding left by 2 bits.
2. Append the new character's 2-bit encoding.
3. Remove the oldest character's bits.

We can accomplish this with bitwise operations.

The formula is:

\\[ encoded = ((encoded << 2) \\;|\\; newChar) \\;\\&\\; mask \\]

Where:

- `encoded << 2`: Removes the need to manually shift individual characters; it creates space for the next character.
- `| newChar`: Appends the new character.
- `& mask`: Keeps only the last 20 bits, discarding the oldest character.

### **Step 3: Understand the mask**

We need to retain exactly 20 bits.

```
int mask = (1 << 20) - 1;
```

This produces:

```
00000000000011111111111111111111
```

The lower 20 bits are set to 1.

When we perform:

```
encoded & mask
```

All bits outside the last 20 bits become zero.

Therefore, the encoded integer always represents the latest 10 characters.

### **Step 4: Track occurrences**

We use an integer array:

```
int[] frequency = new int[1 << 20];
```

Why?

Because 20 bits can represent:

\\[ 2^{20} = 1,048,576 \\]

possible DNA sequences.

Each encoded DNA sequence directly maps to an array index.

For every window:

- Frequency `0`: First occurrence.
- Frequency `1`: Second occurrence. Add to the answer.
- Frequency `2` or more: Ignore.

We only need to distinguish the first occurrence from subsequent occurrences, so we can also use a boolean array.

## **5. Complete optimal Java 24 solution**

```java
import java.util.*;

class Solution {

    public List<String> findRepeatedDnaSequences(String s) {

        /*
         * WHY BIT MANIPULATION?
         *
         * DNA contains only four possible characters:
         *
         * A = 00
         * C = 01
         * G = 10
         * T = 11
         *
         * Each character requires exactly 2 bits.
         *
         * A DNA sequence of length 10 requires:
         *
         * 10 * 2 = 20 bits.
         *
         * Java int contains 32 bits, so an entire DNA sequence
         * can be represented using a single int.
         *
         * This avoids creating String objects for every window.
         */

        final int WINDOW_SIZE = 10;

        /*
         * We need 2 bits per character.
         *
         * Total bits required = 10 * 2 = 20.
         *
         * 1 << 20 represents 2^20 possible encoded sequences.
         *
         * Subtracting 1 creates a mask containing 20 ones.
         *
         * Binary:
         * 00000000000011111111111111111111
         */
        final int MASK = (1 << (2 * WINDOW_SIZE)) - 1;

        /*
         * Each possible 20-bit encoding maps to one array index.
         *
         * frequency[encoded] represents how many times
         * a particular DNA sequence has appeared.
         *
         * We use an array instead of HashMap because:
         * - The possible key range is known.
         * - Array access is O(1).
         * - No boxing of integer keys is required.
         */
        int[] frequency = new int[1 << (2 * WINDOW_SIZE)];

        List<String> result = new ArrayList<>();

        /*
         * Current rolling encoding of the DNA window.
         *
         * Initially, no characters have been processed.
         */
        int encoded = 0;

        /*
         * Number of characters processed so far.
         *
         * We cannot consider a window until we have processed
         * at least 10 characters.
         */
        int charactersSeen = 0;

        /*
         * Process each character exactly once.
         *
         * This is a fixed-size sliding window implemented
         * using rolling bit manipulation.
         */
        for (int i = 0; i < s.length(); i++) {

            /*
             * STEP 1: Convert the current DNA character into 2 bits.
             *
             * A -> 00 -> 0
             * C -> 01 -> 1
             * G -> 10 -> 2
             * T -> 11 -> 3
             *
             * A switch expression provides a clear mapping.
             */
            int value = switch (s.charAt(i)) {
                case 'A' -> 0;
                case 'C' -> 1;
                case 'G' -> 2;
                case 'T' -> 3;

                // The problem guarantees valid DNA characters.
                default -> throw new IllegalArgumentException(
                    "Invalid DNA character"
                );
            };

            /*
             * STEP 2: Shift the existing encoding left by 2 bits.
             *
             * Why?
             *
             * Every character occupies 2 bits.
             *
             * Shifting left by 2 bits makes room for
             * the next character at the rightmost position.
             *
             * STEP 3: Append the current character.
             *
             * Bitwise OR inserts its 2-bit representation.
             *
             * STEP 4: Apply the mask.
             *
             * The mask retains only the last 20 bits.
             *
             * This automatically removes the oldest character
             * when the window exceeds 10 characters.
             *
             * Formula:
             *
             * encoded = ((encoded << 2) | value) & MASK
             */
            encoded = ((encoded << 2) | value) & MASK;

            /*
             * STEP 5: Track how many characters we have processed.
             */
            charactersSeen++;

            /*
             * We need exactly 10 characters before checking
             * whether a valid DNA window has been formed.
             */
            if (charactersSeen < WINDOW_SIZE) {
                continue;
            }

            /*
             * STEP 6: Check the occurrence count of this encoding.
             *
             * frequency[encoded] == 0:
             * First occurrence. Just record it.
             *
             * frequency[encoded] == 1:
             * Second occurrence. Add it to the answer.
             *
             * frequency[encoded] >= 2:
             * Already identified as repeated. Do nothing.
             */
            if (frequency[encoded] == 1) {

                /*
                 * This is the second occurrence.
                 *
                 * Decode the 20-bit integer back into
                 * its original 10-character DNA sequence.
                 *
                 * Add it exactly once to the result.
                 */
                result.add(decode(encoded));
            }

            /*
             * Increment the frequency.
             *
             * We could also cap this at 2 because we only
             * care about distinguishing first from repeated.
             */
            frequency[encoded]++;
        }

        return result;
    }

    /*
     * Converts a 20-bit encoded integer back into
     * its corresponding 10-character DNA sequence.
     *
     * Each character occupies exactly 2 bits.
     */
    private String decode(int encoded) {

        char[] dna = new char[10];

        /*
         * Process the 10 characters from right to left.
         *
         * The rightmost 2 bits represent the last character.
         *
         * We repeatedly:
         *
         * 1. Extract the last 2 bits using & 3.
         * 2. Convert the value into its DNA character.
         * 3. Shift right by 2 bits to process the next character.
         */
        for (int i = 9; i >= 0; i--) {

            int value = encoded & 3;

            dna[i] = switch (value) {
                case 0 -> 'A';
                case 1 -> 'C';
                case 2 -> 'G';
                case 3 -> 'T';
                default -> throw new IllegalStateException();
            };

            encoded >>>= 2;
        }

        return new String(dna);
    }
}
```

## **6. Visualize how the rolling encoding works**

Suppose:

```
s = "AAAAACCCCCA"
```

We process characters one at a time.

Each character occupies 2 bits.

```
A = 00
C = 01
G = 10
T = 11
```

After processing the first 10 characters:

```
AAAAACCCCC
```

The encoded value represents:

```
00 00 00 00 00 01 01 01 01 01
```

Now we process the next character, `A`.

Before shifting:

```
00 00 00 00 00 01 01 01 01 01
```

Shift left by 2 bits:

```
00 00 00 00 01 01 01 01 01 00
```

Apply the 20-bit mask:

```
00 00 00 00 01 01 01 01 01 00
```

The new window is:

```
AAAACCCCCA
```

The oldest character has automatically disappeared!

### **Sliding window diagram**

\#chatgpt-mermaid-\_r_4rb\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_4rb\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_4rb\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_4rb\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_4rb\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_4rb\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_4rb\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_4rb\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_4rb\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_4rb\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_4rb\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_4rb\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_4rb\_ p{margin:0;}#chatgpt-mermaid-\_r_4rb\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_4rb\_ .label text,#chatgpt-mermaid-\_r_4rb\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ .node rect,#chatgpt-mermaid-\_r_4rb\_ .node circle,#chatgpt-mermaid-\_r_4rb\_ .node ellipse,#chatgpt-mermaid-\_r_4rb\_ .node polygon,#chatgpt-mermaid-\_r_4rb\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .rough-node .label text,#chatgpt-mermaid-\_r_4rb\_ .node .label text,#chatgpt-mermaid-\_r_4rb\_ .image-shape .label,#chatgpt-mermaid-\_r_4rb\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_4rb\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .rough-node .label,#chatgpt-mermaid-\_r_4rb\_ .node .label,#chatgpt-mermaid-\_r_4rb\_ .image-shape .label,#chatgpt-mermaid-\_r_4rb\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_4rb\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_4rb\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_4rb\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_4rb\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_4rb\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_4rb\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_4rb\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_4rb\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_4rb\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_4rb\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_4rb\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_4rb\_ .icon-shape,#chatgpt-mermaid-\_r_4rb\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_4rb\_ .icon-shape p,#chatgpt-mermaid-\_r_4rb\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_4rb\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_4rb\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_4rb\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_4rb\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_4rb\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_4rb\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_4rb\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_4rb\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_4rb\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_4rb\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_4rb\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_4rb\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_4rb\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_4rb\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_4rb\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_4rb\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .node rect,#chatgpt-mermaid-\_r_4rb\_ .node circle,#chatgpt-mermaid-\_r_4rb\_ .node ellipse,#chatgpt-mermaid-\_r_4rb\_ .node polygon,#chatgpt-mermaid-\_r_4rb\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_4rb\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_4rb\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_4rb\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_4rb\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_4rb\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Read next DNA characterConvert character to 2 bitsShift existing encoding leftby 2Append new 2-bit characterApply 20-bit maskHave 10 characters?Check frequency[encoded]FrequencyFirst occurrenceAdd decoded sequence toanswerIgnore duplicateIncrement frequencyNoYes012 or more

## **7. Alternative optimization: Boolean array**

We can simplify the frequency tracking.

Instead of storing the exact frequency, we only need to know whether an encoding has appeared before.

Use:

```java
boolean[] seen = new boolean[1 << 20];
boolean[] repeated = new boolean[1 << 20];
```

The logic becomes:

```java
if (seen[encoded] && !repeated[encoded]) {
    result.add(decode(encoded));
    repeated[encoded] = true;
}

seen[encoded] = true;
```

This is also optimal in asymptotic complexity.

The integer frequency array is slightly simpler conceptually because it directly models occurrences.

## **8. Complexity analysis**

Let:

- \\(n\\) = length of the input string.
- \\(L = 10\\) = window size.
- \\(K = 2^{20}\\) = number of possible DNA encodings.

| Approach                           | Time Complexity     | Auxiliary Space |
| ---------------------------------- | ------------------- | --------------- |
| Brute force with frequency map     | \\(O(nL)\\)         | \\(O(nL)\\)     |
| Sliding window + HashSets          | \\(O(nL)\\)         | \\(O(nL)\\)     |
| Rolling encoding + HashMap         | \\(O(n)\\) expected | \\(O(n)\\)      |
| Rolling encoding + frequency array | \\(O(n+K)\\)        | \\(O(K)\\)      |

For the optimal solution:

**Time complexity:**

- We iterate through the input exactly once: \\(O(n)\\).
- Each character conversion takes \\(O(1)\\).
- Each rolling encoding operation takes \\(O(1)\\).
- Each frequency array lookup takes \\(O(1)\\).
- Decoding takes \\(O(10)\\), which is constant.

Therefore:

\\[ \boxed{O(n)} \\]

**Space complexity:**

- Frequency array: \\(2^{20}\\) integers.
- Result list: at most \\(O(n)\\) in the theoretical bound.
- Decoding buffer: \\(O(10)\\).

Therefore:

\\[ \boxed{O(2^{20} + n)} \\]

Since the encoding space is fixed:

\\[ \boxed{O(n)} \\]

For this particular problem, the frequency array occupies approximately 4 MiB (1,048,576 integers × 4 bytes).

## **9. Edge cases**

| Input                      | Expected output                      | Reason                               |
| -------------------------- | ------------------------------------ | ------------------------------------ |
| `"AAAAAAAAAA"`             | `[]`                                 | Only one window                      |
| `"AAAAAAAAAAA"`            | `["AAAAAAAAAA"]`                     | Same window occurs twice             |
| `"ACGTACGTAC"`             | `[]`                                 | Exactly one window                   |
| `"AAAAAAAAAAAAA"`          | `["AAAAAAAAAA"]`                     | Same sequence appears multiple times |
| `"ACGTACGTACGT"`           | `["ACGTACGTAC"]`                     | Repeated overlapping sequence        |
| String length less than 10 | Not possible under given constraints | No valid window                      |

**Important edge case: overlapping windows**

Consider:

```
AAAAAAAAAAA
```

Its windows are:

```
AAAAAAAAAA
AAAAAAAAAA
```

They overlap, but both are valid occurrences.

Our rolling encoding handles this automatically.

## **10. Interviewer follow-up questions**

### **Q1. Why can we use an integer to represent a DNA sequence?**

Because there are only four possible characters.

Each character requires:

\\[ \log_2(4) = 2 \text{ bits} \\]

Ten characters require:

\\[ 10 \times 2 = 20 \text{ bits} \\]

A Java integer has 32 bits, so the complete sequence fits.

### **Q2. Why do we use a mask?**

The mask ensures that we retain only the last 20 bits.

Without the mask, the encoded integer would continue accumulating older characters, and it would no longer represent just the current 10-character window.

### **Q3. Why use bitwise OR instead of addition?**

Because the last two bits are guaranteed to be zero after shifting left by two positions.

Therefore, OR safely inserts the new character's two-bit representation.

Addition would also work in this specific situation, but OR expresses the bit-packing operation more clearly.

### **Q4. Can we use a HashMap instead of an array?**

Yes.

```
Map<Integer, Integer> frequency = new HashMap<>();
```

This avoids allocating space for all \\(2^{20}\\) possible sequences.

However, the array offers predictable constant-time access and avoids hashing and boxing overhead.

### **Q5. What if the DNA alphabet contains eight possible characters?**

Each character would require:

\\[ \log_2(8) = 3 \text{ bits} \\]

For a window of length 10:

\\[ 10 \times 3 = 30 \text{ bits} \\]

This still fits inside a Java integer.

### **Q6. What if the window size increases to 16?**

Each character requires 2 bits:

\\[ 16 \times 2 = 32 \text{ bits} \\]

We can use a Java `long` for safer handling and construct a 32-bit mask.

For larger windows, we may need `long` or a different rolling-hash representation.

### **Q7. Why do we add the sequence when frequency equals 1?**

Because frequency 1 means we are seeing the sequence for the second time.

Once we add it, its frequency becomes 2.

Subsequent occurrences will have frequencies 2, 3, and so on, so it will never be added again.

### **Q8. What is the difference between a rolling hash and our encoding?**

A traditional rolling hash computes a numeric fingerprint of a window. Different strings can potentially produce the same hash.

Here, we use a **collision-free encoding** because each character has a unique 2-bit representation and the entire sequence fits into 20 bits.

Therefore, two different DNA sequences cannot have the same encoded integer.

## **11. What I would recommend in an interview**

I would approach this problem in three stages:

1. **Start with HashMap:** Explain that we generate every 10-character substring and track its frequency.
2. **Improve with fixed-size sliding window:** Explain that we process each window once and add duplicates only on their second occurrence.
3. **Present bit manipulation:** Explain that the alphabet has only four characters, so each character needs 2 bits. We can encode the entire window in 20 bits and use a frequency array.

The key insight worth remembering is:

**When the input alphabet is very small, consider encoding characters using fewer bits instead of storing entire strings.**

This pattern is useful in DNA sequence problems, compact state representations, rolling hashes, substring matching, and other fixed-size window problems.
