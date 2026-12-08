# **1842. Next Palindrome Using Same Digits**

**Difficulty:** Hard\
**Primary pattern:** Two Pointers + Next Permutation + Greedy

## **0. Simplifying the problem**

You are given a number represented as a string. You need to:

1. Rearrange its digits.
2. Use exactly the same digits (no digit can be added or removed).
3. Form a palindrome.
4. Make that palindrome strictly greater than the original number.
5. Return the **smallest possible palindrome greater than the original number**.
6. If no such palindrome exists, return an empty string `""`.

### **Important observation**

A palindrome reads identically from left to right and right to left.

For example:

```
12321
```

Its first half is `12`, its middle digit is `3`, and its second half is `21`.

A palindrome is completely determined by:

- Its first half.
- Its middle digit (if the length is odd).

The second half is simply the reverse of the first half.

**This observation is the key to solving the problem efficiently.**

## **1. Clarifying questions to ask the interviewer**

| Question                                              | Why ask it?                                                                                                |
| ----------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| Is the input guaranteed to be a palindrome?           | Determines whether we can directly extract and manipulate its first half. Yes, it is guaranteed.           |
| Can the number exceed Java's `long` range?            | Determines whether numeric conversion is safe. The length can be up to \\(10^5\\), so we must use strings. |
| Should the result be strictly greater than the input? | Clarifies whether an identical palindrome is acceptable. It must be strictly greater.                      |
| What should we return if no valid palindrome exists?  | Confirms failure handling. Return `""`.                                                                    |
| Can digits repeat?                                    | Determines whether duplicate permutations must be handled correctly. Yes, repeated digits are allowed.     |

**Constraint that drives our solution:** `1 <= num.length <= 100000`.

We cannot convert the input into an integer or generate all permutations.

## **2. Core intuition: Reduce the problem to Next Permutation**

This problem looks like a palindrome-generation problem, but it is actually a **Next Permutation problem on half of a string**.

Consider:

```
num = "45544554"

Index:       0 1 2 3 4 5 6 7
Digits:      4 5 5 4 4 5 5 4

Left half:   4 5 5 4
Right half:  4 5 5 4
```

The left half completely determines the right half.

If we change the left half to:

```
4554 -> 5445
```

We automatically obtain:

```
45544554
    |
    v
54455445
```

The resulting palindrome is the smallest palindrome greater than the original.

### **Why does changing only the left half work?**

Consider an even-length palindrome:

```
123321
```

Its structure is:

```
LEFT HALF | REVERSE(LEFT HALF)
   123    |       321
```

For an odd-length palindrome:

```
12321
```

Its structure is:

```
LEFT HALF | MIDDLE | REVERSE(LEFT HALF)
    12    |   3    |       21
```

The middle digit cannot be moved because the input is already a palindrome and all digits except the middle digit occur in mirrored pairs.

Therefore:

- Even length: rearrange the first `n / 2` digits.
- Odd length: rearrange the first `n / 2` digits and preserve the middle digit.
- Reconstruct the second half by reversing the first half.

### **The connection to Next Permutation**

Suppose the first half is:

```
1 2 5 4 3
```

We want the smallest permutation strictly greater than this sequence.

The standard Next Permutation algorithm does exactly that.

It uses three operations:

**Step 1: Find the pivot**

Scan from right to left and find the first position where:

```
arr[i] < arr[i + 1]
```

For:

```
1 2 5 4 3
```

The pivot is `2` because `2 < 5`.

Everything after the pivot is in descending order.

**Step 2: Find the successor**

Scan from right to left and find the first element greater than the pivot.

```
1 2 5 4 3
  ^     ^
pivot successor
```

The successor is `3`.

Swap them:

```
1 3 5 4 2
```

**Step 3: Reverse the suffix**

Reverse everything after the pivot:

```
1 3 2 4 5
```

This is the smallest permutation greater than the original.

Finally, mirror it to construct the palindrome.

```
Left half:       13245
Middle:          unchanged, if present
Right half:      54231
```

### **Visualizing the optimal algorithm**

\#chatgpt-mermaid-\_r_6jm\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_6jm\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_6jm\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_6jm\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_6jm\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_6jm\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_6jm\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_6jm\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_6jm\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_6jm\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_6jm\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_6jm\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_6jm\_ p{margin:0;}#chatgpt-mermaid-\_r_6jm\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_6jm\_ .label text,#chatgpt-mermaid-\_r_6jm\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ .node rect,#chatgpt-mermaid-\_r_6jm\_ .node circle,#chatgpt-mermaid-\_r_6jm\_ .node ellipse,#chatgpt-mermaid-\_r_6jm\_ .node polygon,#chatgpt-mermaid-\_r_6jm\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .rough-node .label text,#chatgpt-mermaid-\_r_6jm\_ .node .label text,#chatgpt-mermaid-\_r_6jm\_ .image-shape .label,#chatgpt-mermaid-\_r_6jm\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_6jm\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .rough-node .label,#chatgpt-mermaid-\_r_6jm\_ .node .label,#chatgpt-mermaid-\_r_6jm\_ .image-shape .label,#chatgpt-mermaid-\_r_6jm\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_6jm\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_6jm\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_6jm\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_6jm\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_6jm\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_6jm\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_6jm\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_6jm\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_6jm\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_6jm\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_6jm\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_6jm\_ .icon-shape,#chatgpt-mermaid-\_r_6jm\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_6jm\_ .icon-shape p,#chatgpt-mermaid-\_r_6jm\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_6jm\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_6jm\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_6jm\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_6jm\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_6jm\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_6jm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_6jm\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_6jm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_6jm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_6jm\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_6jm\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_6jm\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_6jm\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_6jm\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_6jm\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_6jm\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .node rect,#chatgpt-mermaid-\_r_6jm\_ .node circle,#chatgpt-mermaid-\_r_6jm\_ .node ellipse,#chatgpt-mermaid-\_r_6jm\_ .node polygon,#chatgpt-mermaid-\_r_6jm\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_6jm\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_6jm\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_6jm\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_6jm\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_6jm\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Input palindromeExtract first halfFind pivot from rightPivot exists?Return empty stringFind rightmost successorSwap pivot and successorReverse suffixMirror updated first halfPreserve middle digit if oddReturn next palindromeNoYes

## **3. All possible approaches**

### **Approach 1: Brute force — Generate all valid permutations**

**Mental model:**

Instead of being clever, generate every distinct permutation of the first half.

For each permutation:

1. Check whether it is lexicographically greater than the original first half.
2. If yes, construct its palindrome.
3. Keep the smallest valid palindrome.

We sort the first half initially and skip duplicate characters during backtracking.

This is useful for understanding correctness, but impossible for large inputs.

### **Approach 2: Optimal — Next Permutation on the first half**

Instead of generating every permutation, directly calculate the immediate next lexicographical permutation.

This is the solution we should present in an interview.

The following implementation includes both approaches.

## **4. Java 24 implementation**

```java

import java.util.Arrays;

class Solution {

    /*
     * APPROACH 1: BRUTE FORCE
     *
     * Core idea:
     * A palindrome is completely determined by its first half.
     * Therefore, generate all distinct permutations of the first half,
     * construct their corresponding palindromes, and select the smallest
     * palindrome strictly greater than the original.
     *
     * We sort the half initially so that duplicate digits appear together.
     * During backtracking, we skip duplicate choices at the same recursion
     * level to avoid generating identical permutations.
     *
     * Time Complexity:
     * Let m = n / 2.
     * Let P = m! / (f1! * f2! * ... * fk!), where fi is the frequency
     * of each distinct digit in the first half.
     *
     * Generating all distinct permutations takes O(P * m).
     * Constructing and comparing the candidate also takes O(n) per
     * completed permutation.
     *
     * Total: O(P * n), excluding initial sorting.
     *
     * Space Complexity:
     * O(n) for the recursion stack, current permutation, and result.
     *
     * This approach is factorial in the worst case and cannot handle
     * the constraint n <= 100000.
     */

    public String bruteForce(String num) {

        int n = num.length();
        int m = n / 2;

        char[] half = num.substring(0, m).toCharArray();

        // Sorting makes duplicate elimination straightforward.
        Arrays.sort(half);

        // Stores the smallest valid palindrome found so far.
        String[] best = {null};

        // Tracks which digits have already been used.
        boolean[] used = new boolean[m];

        // Stores the permutation currently being constructed.
        char[] current = new char[m];

        generate(
            num,
            half,
            used,
            current,
            0,
            best
        );

        return best[0] == null ? "" : best[0];
    }

    private void generate(
        String original,
        char[] half,
        boolean[] used,
        char[] current,
        int index,
        String[] best
    ) {

        int m = half.length;

        // A complete permutation has been generated.
        if (index == m) {

            String candidateHalf = new String(current);

            // A valid answer must be strictly greater than the
            // original first half.
            String originalHalf = original.substring(0, m);

            if (candidateHalf.compareTo(originalHalf) <= 0) {
                return;
            }

            // Reconstruct the complete palindrome.
            String candidate = buildPalindrome(
                original,
                candidateHalf
            );

            // Keep the smallest valid candidate.
            if (best[0] == null ||
                candidate.compareTo(best[0]) < 0) {

                best[0] = candidate;
            }

            return;
        }

        for (int i = 0; i < m; i++) {

            // This digit has already been selected.
            if (used[i]) {
                continue;
            }

            // Skip duplicate digits at the same recursion level.
            // This prevents generating identical permutations.
            if (i > 0 &&
                half[i] == half[i - 1] &&
                !used[i - 1]) {

                continue;
            }

            used[i] = true;
            current[index] = half[i];

            generate(
                original,
                half,
                used,
                current,
                index + 1,
                best
            );

            // Backtracking: make the digit available again.
            used[i] = false;
        }
    }


    /*
     * APPROACH 2: OPTIMAL SOLUTION
     *
     * Core idea:
     * Find the next permutation of the first half and mirror it.
     *
     * Why does this work?
     *
     * 1. Every palindrome is uniquely determined by its first half
     *    and, for odd lengths, its middle digit.
     *
     * 2. The middle digit is fixed because the input is already a
     *    palindrome.
     *
     * 3. The first half determines the numerical ordering of the
     *    complete palindrome. If two palindrome candidates have
     *    different first halves, the one with the lexicographically
     *    larger first half is numerically larger.
     *
     * 4. Therefore, the smallest palindrome greater than the input
     *    is obtained by finding the immediate next permutation of
     *    its first half.
     *
     * Time Complexity:
     * O(n):
     * - Extracting the first half: O(n).
     * - Finding the pivot: O(n).
     * - Finding the successor: O(n).
     * - Reversing the suffix: O(n).
     * - Building the final palindrome: O(n).
     *
     * Each operation scans at most a linear number of characters.
     *
     * Space Complexity:
     * O(n):
     * - Character array for the first half: O(n).
     * - StringBuilder for the resulting palindrome: O(n).
     *
     * No recursion, sorting, or additional data structures are needed.
     */

    public String nextPalindrome(String num) {

        int n = num.length();

        // A palindrome of length 1 has no alternative arrangement.
        if (n <= 1) {
            return "";
        }

        int m = n / 2;

        // Only the first half needs to be rearranged.
        char[] half = num.substring(0, m).toCharArray();


        /*
         * STEP 1: FIND THE PIVOT
         *
         * Start from the right and find the first position where:
         *
         * half[i] < half[i + 1]
         *
         * Why?
         *
         * Everything to the right of this position is non-increasing.
         * Therefore, that suffix is already the largest possible
         * arrangement of its existing digits.
         *
         * To obtain the next permutation, we must increase the pivot.
         *
         * Example:
         *
         * 1 2 5 4 3
         *     ^
         *     pivot = 2
         *
         * The suffix 5 4 3 is in descending order.
         */

        int pivot = m - 2;

        while (pivot >= 0 &&
               half[pivot] >= half[pivot + 1]) {

            pivot--;
        }

        // No pivot means the entire first half is already in
        // descending order.
        //
        // It is the largest possible permutation of these digits.
        // Consequently, no larger palindrome can be constructed.
        if (pivot < 0) {
            return "";
        }


        /*
         * STEP 2: FIND THE SUCCESSOR
         *
         * Find the rightmost character greater than half[pivot].
         *
         * Why the rightmost character?
         *
         * The suffix is non-increasing.
         * Scanning from right to left finds the smallest digit
         * that is strictly greater than the pivot.
         *
         * Choosing this digit ensures that the increase is minimal.
         *
         * Example:
         *
         * 1 2 5 4 3
         *   ^     ^
         * pivot   successor
         *
         * The successor is 3.
         */

        int successor = m - 1;

        while (half[successor] <= half[pivot]) {
            successor--;
        }


        /*
         * STEP 3: SWAP PIVOT AND SUCCESSOR
         *
         * Before:
         * 1 2 5 4 3
         *
         * After:
         * 1 3 5 4 2
         *
         * We have now created a permutation strictly greater
         * than the original first half.
         */

        swap(half, pivot, successor);


        /*
         * STEP 4: REVERSE THE SUFFIX
         *
         * Reverse all characters after the pivot.
         *
         * Before:
         * 1 3 | 5 4 2
         *
         * After:
         * 1 3 | 2 4 5
         *
         * Why?
         *
         * Before swapping, the suffix was in descending order.
         * After swapping, it is still arranged such that reversing
         * it gives the smallest possible suffix.
         *
         * This guarantees the immediate next permutation rather
         * than merely some larger permutation.
         */

        reverse(half, pivot + 1, m - 1);


        /*
         * STEP 5: RECONSTRUCT THE PALINDROME
         *
         * Suppose the updated first half is:
         *
         * 1 3 2
         *
         * For even length:
         *
         * 132 + 231 = 132231
         *
         * For odd length:
         *
         * 132 + middle + 231
         *
         * The middle digit must remain unchanged.
         *
         * StringBuilder avoids unnecessary intermediate string
         * concatenations.
         */

        StringBuilder result = new StringBuilder(n);

        // Append the updated first half.
        for (char digit : half) {
            result.append(digit);
        }

        // For odd-length palindromes, preserve the original
        // middle character.
        if (n % 2 == 1) {
            result.append(num.charAt(m));
        }

        // Append the reverse of the updated first half.
        for (int i = m - 1; i >= 0; i--) {
            result.append(half[i]);
        }

        return result.toString();
    }


    /*
     * Swap two positions in the character array.
     *
     * Time: O(1)
     * Space: O(1)
     */
    private void swap(char[] arr, int i, int j) {

        char temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }


    /*
     * Reverse the inclusive range [left, right].
     *
     * Two pointers approach:
     * - Swap the leftmost and rightmost characters.
     * - Move both pointers towards the center.
     *
     * Time: O(right - left + 1)
     * Space: O(1)
     */
    private void reverse(char[] arr, int left, int right) {

        while (left < right) {

            swap(arr, left, right);

            left++;
            right--;
        }
    }


    /*
     * Helper for the brute-force approach.
     *
     * Builds a palindrome from a given first half.
     *
     * Time: O(n)
     * Space: O(n)
     */
    private String buildPalindrome(
        String original,
        String left
    ) {

        int n = original.length();

        StringBuilder result = new StringBuilder(n);

        result.append(left);

        if (n % 2 == 1) {
            result.append(original.charAt(n / 2));
        }

        result.append(new StringBuilder(left).reverse());

        return result.toString();
    }
}

```

## **5. Detailed dry runs**

### **Example 1: Even-length palindrome**

Input:

```
num = "1221"
```

**Step 1: Extract first half**

```
Original: 1 2 2 1

Left half: 1 2
```

**Step 2: Find pivot**

```
1 2
^
```

Since `1 < 2`, pivot = 0.

**Step 3: Find successor**

The rightmost element greater than `1` is `2`.

**Step 4: Swap**

```
2 1
```

**Step 5: Reverse suffix**

Nothing to reverse.

**Step 6: Construct palindrome**

```
Left half:  2 1
Right half: 1 2

Result: 2112
```

Output:

```
"2112"
```

### **Example 2: No possible answer**

Input:

```
num = "32123"
```

Extract first half:

```
3 2
```

Find pivot:

```
3 2
```

Check:

```
3 < 2 ? No
```

No pivot exists.

The first half is already the maximum permutation of its digits.

Therefore:

```
Output: ""
```

### **Example 3: Repeated digits**

Input:

```
num = "45544554"
```

First half:

```
4 5 5 4
```

Find pivot:

```
4 5 5 4
^
```

The first position satisfies `4 < 5`.

Find successor:

```
4 5 5 4
      ^
```

The rightmost digit greater than `4` is `5`.

Swap:

```
5 5 4 4
```

Reverse suffix after pivot:

```
5 4 4 5
```

Construct palindrome:

```
Left:   5 4 4 5
Right:  5 4 4 5

Result: 54455445
```

Output:

```
"54455445"
```

## **6. Edge cases**

| Input        | Expected output | Reason                        |
| ------------ | --------------- | ----------------------------- |
| `"1"`        | `""`            | Single digit                  |
| `"11"`       | `""`            | Only one possible arrangement |
| `"1221"`     | `"2112"`        | Basic even-length case        |
| `"12321"`    | `"21312"`       | Odd-length case               |
| `"32123"`    | `""`            | First half is descending      |
| `"99999"`    | `""`            | All digits identical          |
| `"1001"`     | `""`            | No next permutation           |
| `"45544554"` | `"54455445"`    | Repeated digits               |
| `"123321"`   | `"213312"`      | Even-length palindrome        |

**Important interview pitfalls:**

1. Do not convert the input to `long` or `BigInteger`. String length can reach 100,000.
2. Do not rearrange the entire string. Only the first half needs modification.
3. Do not modify the middle digit of an odd-length palindrome.
4. When finding the successor, use `>` rather than `>=`.
5. Remember to reverse the suffix after swapping.
6. Handle the case where no pivot exists.

## **7. Complexity comparison**

Let \\(n\\) represent the input length and \\(m = \lfloor n/2 \rfloor\\).

| Approach                  | Time complexity                | Auxiliary space | Practical? |
| ------------------------- | ------------------------------ | --------------- | ---------- |
| Generate all permutations | \\(O(m! \cdot n)\\) worst case | \\(O(n)\\)      | No         |
| Next Permutation          | \\(O(n)\\)                     | \\(O(n)\\)      | Yes        |

The optimal algorithm is linear because every operation involves at most a constant number of scans over the first half or the final output.

## **8. Interviewer follow-up questions and answers**

**Q1. Why can we ignore the second half completely?**

Because a palindrome's second half is uniquely determined by its first half. Changing the first half and mirroring it automatically produces a valid palindrome.

**Q2. Why does the middle digit remain unchanged?**

In an odd-length palindrome, every digit outside the middle occurs in mirrored pairs. The middle digit is the only digit with an odd frequency, so it must occupy the center.

**Q3. Why do we need the rightmost element greater than the pivot?**

The suffix is non-increasing. Its rightmost element greater than the pivot is the smallest available value that can increase the pivot. This minimizes the increase.

**Q4. Why do we reverse the suffix instead of sorting it?**

The suffix is already in descending order. Reversing it makes it ascending in linear time. Sorting would unnecessarily increase the operation to \\(O(n \log n)\\).

**Q5. What happens if all digits in the first half are identical?**

No next permutation exists. The algorithm cannot find a pivot and returns `""`.

**Q6. Could we solve this using a frequency array of size 10?**

A frequency array alone does not directly identify the next permutation. We would still need to construct the smallest greater arrangement while preserving the prefix. Next Permutation solves this more directly.

**Q7. Why does lexicographical comparison work for numeric strings?**

All candidates have the same length and contain decimal digits. For equal-length non-negative numeric strings, lexicographical order is equivalent to numerical order.

**Q8. Can this algorithm work for a palindrome with 100,000 digits?**

Yes. It performs linear-time operations and avoids numeric conversion, recursion, and factorial permutation generation.

**Q9. Can we achieve O(1) auxiliary space?**

The next permutation operation itself uses O(1) auxiliary space because it modifies a character array in place. However, Java strings are immutable, and constructing the returned palindrome requires O(n) output space. The overall implementation therefore uses O(n) space.

**Q10. What LeetCode problem should we practice next?**

The most relevant prerequisite is 31. Next Permutation. It teaches the exact pivot, successor, swap, and suffix-reversal technique used here.

## **9. Final interview takeaway**

Remember this transformation:

```
Next Palindrome Using Same Digits
                 |
                 v
        Extract First Half
                 |
                 v
          Next Permutation
                 |
                 v
         Preserve Middle Digit
                 |
                 v
           Mirror First Half
                 |
                 v
             Answer
```

**The most important insight:**

Whenever a problem asks you to rearrange a palindrome while preserving its palindromic property, first investigate whether you can operate on just one half.

Here, that observation transforms a seemingly complicated permutation problem into a simple linear-time Next Permutation problem.

**Interview recommendation:** Explain the palindrome symmetry first, then derive Next Permutation. This demonstrates the reasoning behind the optimization rather than just recalling an algorithm.

For further reading: [Problem statement and examples](https://leetcode.ca/2020-12-15-1842-Next-Palindrome-Using-Same-Digits/?utm_source=chatgpt.com) · [Next Permutation solution reference](https://walkccc.me/LeetCode/problems/1842/?utm_source=chatgpt.com).

























































-----------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------
















These two steps are actually the **most important part of Next Permutation**. Once you understand *why* we choose the successor and *why* we reverse the suffix, you won't need to memorize the algorithm.

Let's build the intuition from scratch.

# **1. First, understand what we are trying to achieve**

Suppose we have:

```
1 2 5 4 3
```

We want the **smallest permutation that is strictly greater** than this number.

Some permutations greater than it are:

```
1 3 2 4 5
1 3 2 5 4
1 3 4 2 5
1 4 2 3 5
2 1 3 4 5
```

Which one should we choose?

Obviously:

```
1 3 2 4 5
```

Why?

Because it is the smallest possible number greater than the original.

This gives us two goals:

1. Increase the number by the smallest possible amount.
2. After increasing it, make the remaining digits as small as possible.

**Step 2 achieves goal 1. Step 3 achieves goal 2.**

Keep this mental model in mind.

# **2. Step 2: Find the successor**

Let's start with:

```
1 2 5 4 3
  ^
 pivot
```

We already found the pivot in Step 1:

```
int pivot = m - 2;

while (pivot >= 0 && arr[pivot] >= arr[pivot + 1]) {
    pivot--;
}
```

The pivot is `2`.

Our goal is to make the number slightly bigger.

## **2.1 What does successor actually mean?**

The successor is:

**The smallest digit in the suffix that is strictly greater than the pivot.**

Our current number:

```
1 2 | 5 4 3
    |
   pivot
```

The suffix contains:

```
5, 4, 3
```

We need a digit greater than `2`.

Possible choices:

| Candidate | Greater than 2? | Increase |
| --------- | --------------- | -------- |
| 5         | Yes             | Large    |
| 4         | Yes             | Medium   |
| 3         | Yes             | Smallest |

Therefore, we should select `3`.

```
1 2 5 4 3
    ^   ^
  pivot successor
```

Notice something important:

**We don't select the largest digit. We select the smallest digit that is greater than the pivot.**

Why?

Because we want to increase the number as little as possible.

## **2.2 Why do we scan from RIGHT to LEFT?**

This is where the real intuition comes in.

Remember how we found the pivot?

We scanned from right to left until we found:

```
arr[i] < arr[i + 1]
```

That means everything after the pivot is in descending order.

For example:

```
1 2 | 5 4 3
      --------
      Descending
```

The suffix is:

```
5 4 3
```

It is already sorted in descending order.

Therefore, the smallest element greater than `2` is the **rightmost element that is greater than&#x20;**`2`.

Let's scan:

```
5 4 3
      ^
      3 > 2? Yes!
```

We found our answer immediately.

Java code:

```
int successor = arr.length - 1;

while (arr[successor] <= arr[pivot]) {
    successor--;
}
```

Notice the condition:

```
arr[successor] <= arr[pivot]
```

We keep moving left while the current element is less than or equal to the pivot.

We stop when:

```
arr[successor] > arr[pivot]
```

That is exactly what we want.

# **3. Multiple examples of finding the successor**

Let's make sure the idea is crystal clear.

### **Example 1: Simple case**

```
1 2 5 4 3
  ^
 pivot = 2
```

Suffix:

```
5 4 3
```

Scan from right:

```
3 > 2? YES
```

Successor = `3`.

We don't need to scan further.

### **Example 2: Successor is in the middle**

```
1 4 7 6 5 3
  ^
 pivot = 4
```

Suffix:

```
7 6 5 3
```

Scan from right:

```
3 > 4? NO
5 > 4? YES
```

Successor = `5`.

Notice:

```
1 4 7 6 5 3
  ^     ^
pivot successor
```

We select `5`, not `7` or `6`.

Because `5` is the smallest digit greater than `4`.

### **Example 3: Duplicate digits**

This example is extremely important.

```
1 2 5 4 4
  ^
 pivot = 2
```

Suffix:

```
5 4 4
```

Scan from right:

```
4 > 2? YES
```

Successor = `4`.

It doesn't matter that another `4` exists.

We can choose either occurrence because the digits are identical.

Swap one of them with the pivot.

### **Example 4: Pivot is 5**

```
1 5 9 8 7 6
  ^
 pivot = 5
```

Suffix:

```
9 8 7 6
```

Scan from right:

```
6 > 5? YES
```

Successor = `6`.

We choose `6` because it is the smallest possible increase.

### **Example 5: Why the descending suffix matters**

Consider:

```
1 3 8 7 6 5
  ^
 pivot = 3
```

Suffix:

```
8 7 6 5
```

The suffix is descending.

Scanning from right:

```
5 > 3? YES
```

We immediately find the smallest suffix digit greater than the pivot.

This works because the suffix is descending.

**Important:** If the suffix were not descending, we could not blindly use the rightmost greater element.

The pivot-finding step guarantees this property.

# **4. Step 3: Reverse the suffix**

Now comes the second important idea.

We continue with our first example.

Original:

```
1 2 5 4 3
```

Pivot = `2`

Successor = `3`

We swap them.

Before swapping:

```
1 2 5 4 3
  ^     ^
```

After swapping:

```
1 3 5 4 2
```

Now ask yourself:

**Are we finished?**

No!

We have successfully created a number greater than the original, but is it the smallest possible greater number?

Not yet.

Look at the suffix:

```
1 3 | 5 4 2
```

It is:

```
5 4 2
```

We want this suffix to be as small as possible.

What is the smallest arrangement of these same digits?

```
2 4 5
```

So we reverse the suffix:

```
Before: 5 4 2
After:  2 4 5
```

Final result:

```
1 3 2 4 5
```

This is the immediate next permutation.

## **4.1 Why does reversing work?**

Remember one critical property:

**Before swapping, the suffix was already in descending order.**

Example:

```
1 2 | 5 4 3
```

After swapping the pivot and successor:

```
1 3 | 5 4 2
```

The suffix remains in descending order.

Why?

We chose the rightmost element greater than the pivot.

All elements to its right are less than or equal to the pivot.

All elements between the successor and the pivot's original next position are greater than or equal to the successor.

After swapping, the suffix remains non-increasing.

Therefore:

```
5 4 2
```

is descending.

To make it the smallest possible arrangement, we simply reverse it:

```
2 4 5
```

No sorting is needed!

# **5. Multiple examples of reversing the suffix**

### **Example 1: Three elements**

Before swap:

```
1 2 5 4 3
```

After swap:

```
1 3 5 4 2
```

Suffix:

```
5 4 2
```

Reverse:

```
2 4 5
```

Final:

```
1 3 2 4 5
```

### **Example 2: Four elements**

Input:

```
1 4 7 6 5 3
```

Pivot = `4`

Successor = `5`

After swap:

```
1 5 7 6 4 3
```

Suffix:

```
7 6 4 3
```

Reverse:

```
3 4 6 7
```

Final:

```
1 5 3 4 6 7
```

Compare:

```
Original: 147653
Answer:   153467
```

The answer is the smallest permutation greater than the original.

### **Example 3: Duplicate elements**

Input:

```
2 2 5 4 3
    ^
  pivot
```

Successor = `3`.

After swapping:

```
2 2 5 4 3
    ^   ^
    3   5

2 3 5 4 2
```

Reverse suffix:

```
2 3 | 2 4 5
```

Final:

```
2 3 2 4 5
```

Repeated digits are handled naturally.

### **Example 4: Suffix with many elements**

Input:

```
1 2 9 8 7 6 5 4 3
  ^
 pivot
```

Successor = `3`.

After swapping:

```
1 3 9 8 7 6 5 4 2
```

Reverse suffix:

```
9 8 7 6 5 4 2
```

Becomes:

```
2 4 5 6 7 8 9
```

Final:

```
1 3 2 4 5 6 7 8 9
```

Notice how reversing converts the largest possible suffix arrangement into the smallest possible suffix arrangement.

# **6. The mathematical intuition: Why are these two steps optimal?**

This is the part that will help you derive the algorithm even if you forget the code.

Suppose we have:

```
A | P | S
```

Where:

- `A` = prefix before pivot.
- `P` = pivot.
- `S` = suffix in descending order.

For example:

```
1 2 | 5 4 3
```

We need the smallest permutation greater than this.

There are two possibilities.

**Option 1: Change something in the prefix&#x20;**`A`**.**

That would increase an earlier digit, producing a much larger number.

For example:

```
2 1 3 4 5
```

**Option 2: Keep&#x20;**`A`**&#x20;unchanged and increase&#x20;**`P`**.**

This produces a smaller increase because we change a digit as far to the right as possible.

Therefore, we must modify the pivot.

Now, which digit should replace `P`?

We choose the smallest digit greater than `P`.

Finally, what should we do with the remaining suffix?

Arrange it in ascending order to get the smallest possible result.

This gives us:

```
1 2 | 5 4 3
      |
      v
1 3 | 5 4 2
      |
      v
1 3 | 2 4 5
```

This is why the algorithm is optimal.

# **7. How this applies to Next Palindrome Using Same Digits**

Now let's connect everything back to your original problem.

Input:

```
num = "123321"
```

Extract the first half:

```
1 2 3
```

### **Step 1: Find pivot**

```
1 2 3
  ^
```

Pivot = `2`.

### **Step 2: Find successor**

```
1 2 3
    ^
```

Successor = `3`.

Why? Because `3` is the smallest digit greater than `2`.

### **Step 3: Swap**

```
1 3 2
```

### **Step 4: Reverse suffix**

Only one digit exists after the pivot, so nothing changes.

```
1 3 2
```

### **Step 5: Mirror**

```
First half:  1 3 2
Middle:      Nothing
Second half: 2 3 1

Palindrome: 132231
```

Answer:

```
"132231"
```

# **8. Java code: Only these two steps**

Let's isolate the code so you can remember it.

```java

/*
 * STEP 2: Find the successor.
 *
 * The suffix is already in descending order.
 * Therefore, scanning from right to left finds the
 * smallest element that is greater than the pivot.
 */
int successor = arr.length - 1;

while (arr[successor] <= arr[pivot]) {
    successor--;
}

/*
 * STEP 3A: Swap pivot and successor.
 */
swap(arr, pivot, successor);

/*
 * STEP 3B: Reverse everything after the pivot.
 *
 * The suffix was descending.
 * Reversing it makes it ascending, which is its
 * smallest possible arrangement.
 */
reverse(arr, pivot + 1, arr.length - 1);

```

# **9. Never-forget mental model**

Don't memorize the code. Memorize these three questions:

| Step           | Ask yourself                                                                        | Action                                         |
| -------------- | ----------------------------------------------------------------------------------- | ---------------------------------------------- |
| Find pivot     | Where can I make the smallest possible increase?                                    | Find the first increasing pair from the right. |
| Find successor | What is the smallest digit that can replace the pivot and make it bigger?           | Find the rightmost digit greater than pivot.   |
| Reverse suffix | After increasing the pivot, how do I make everything after it as small as possible? | Reverse the descending suffix.                 |

The entire algorithm can be remembered with one sentence:

**Find where to increase, increase it by the smallest amount, and make everything after it as small as possible.**

And one final trick:

```
SUCCESSOR = Rightmost digit > PIVOT

REVERSE   = Make suffix ASCENDING
```

If you understand these two statements, you understand Next Permutation. You don't need to memorize it mechanically.
