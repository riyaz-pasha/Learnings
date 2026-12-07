,¯# Sliding Window: From Zero to Mastery (Java)

## Chapter 1: What is a sliding window?

A sliding window is a **range** inside an array or string. The range is `[left, right]`. You move the range one step at a time instead of recomputing everything from scratch.

```
index:   0   1   2   3   4   5   6   7
array:  [2] [1] [5] [1] [3] [2] [4] [6]
              L-------R
              window = [1, 5, 1]
```

Two ideas make it work:

1. **Reuse work.** When the window moves, only one element enters and one leaves. Don't recompute the rest.
2. **Both pointers only move forward.** `right` expands the window. `left` shrinks it. Neither goes back. That's why the total work is O(n).

---

## Chapter 2: The core intuition (brute force vs window)

**Problem:** Max sum of any 3 consecutive numbers in `[2, 1, 5, 1, 3, 2]`.

**Brute force:** For every start index, add 3 numbers.

```
[2 1 5] 1 3 2   -> 2+1+5 = 8
 2 [1 5 1] 3 2  -> 1+5+1 = 7   (re-added 1 and 5 again!)
 2 1 [5 1 3] 2  -> 5+1+3 = 9   (re-added 5 and 1 again!)
```

Cost: O(n·k). We keep adding the same numbers.

**Window idea:** The next window shares k-1 elements with the previous one.

```
old window:  [2 1 5]        sum = 8
slide right: 2 [1 5 1]
             new sum = old sum - 2 (left leaves) + 1 (right enters) = 7
```

Cost: O(n). Each element enters once and leaves once.

> **The one-line rule:** Sliding window turns "recompute every subarray" into "update by adding one element and removing one element."

---

## Chapter 3: How to recognize a sliding window problem

Check these signals in order.

**Signal 1: The data is linear.** An array, a string, or a linked list. You need a **contiguous** part of it. Words like *subarray* and *substring* are the strongest hint. *Subsequence* usually means DP, not a window.

**Signal 2: You are asked for an optimum or a count over ranges.**
- longest / shortest / max / min
- "how many subarrays..."
- "does any window satisfy..."

**Signal 3: There is a condition on the range.**
- size is exactly k → **fixed window**
- sum ≤ target, at most K distinct, no repeats → **variable window**

**Signal 4 (the deep test): monotonicity.** Ask yourself:

> "If I **add** an element, does the window get *more* of something (sum, distinct count, zeros)? If I **remove** an element, does it get *less*?"

If the condition behaves in one consistent direction, the window can move greedily. If it doesn't (for example negative numbers break "sum only grows"), the plain window fails.

```mermaid
flowchart TD
    A[Problem about subarray / substring?] -->|No| X[Not sliding window - think DP / subsequence / other]
    A -->|Yes| B{Is window size given as k?}
    B -->|Yes| F[FIXED window]
    B -->|No| C{Find longest / shortest / count with a condition?}
    C -->|No| X
    C -->|Yes| D{Does adding an element only push the condition one way?<br/>e.g. all positives, counts, distinct}
    D -->|Yes| V[VARIABLE window]
    D -->|No: negatives, etc.| P[Prefix sum + HashMap, or monotonic deque]
```

---

## Chapter 4: The four families

| Family | Window size | Goal | Shrink rule |
|---|---|---|---|
| 1. Fixed | always k | max/min/check per window | remove when size > k |
| 2. Variable, **longest** | changes | maximize length | shrink **while invalid** |
| 3. Variable, **shortest** | changes | minimize length | shrink **while valid** |
| 4. Counting | changes | count subarrays | `atMost(K) - atMost(K-1)` or add `right-left+1` |

Plus advanced helpers: monotonic deque (window max/min), frequency arrays with a "missing/matched" counter, and prefix sums for negatives.

---

## Chapter 5: Family 1, Fixed window

### Thought process
1. Window size is **k** (given).
2. Build the first window, or build as you go.
3. Slide: add `a[i]`, remove `a[i-k]`.
4. Record the answer once the window has k elements.

### Template

```java
int fixedWindow(int[] a, int k) {
    int n = a.length;
    int windowSum = 0;          // or count / freq map etc.
    int best = Integer.MIN_VALUE;

    for (int i = 0; i < n; i++) {
        windowSum += a[i];                 // 1. add the new element on the right

        if (i >= k) {
            windowSum -= a[i - k];         // 2. remove the element that fell out on the left
        }

        if (i >= k - 1) {                  // 3. window is full -> use it
            best = Math.max(best, windowSum);
        }
    }
    return best;
}
```

### Dry run (k = 3)

```
a = [2, 1, 5, 1, 3, 2]

i=0: sum=2          (not full yet)
i=1: sum=3          (not full yet)
i=2: sum=8   [2 1 5]        best=8
i=3: sum=8+1-2=7   [1 5 1]  best=8
i=4: sum=7+3-1=9   [5 1 3]  best=9
i=5: sum=9+2-5=6   [1 3 2]  best=9
```

### Example 1: Max average subarray of size k

Same as above. Return `best / (double) k`.

### Example 2: Find all anagrams of `p` in `s` (fixed window + frequency)

The window size is `p.length()`. We need to know if the window has the same letters as `p`.

Trick: keep a `missing` counter. It is the number of needed characters not yet matched. When `missing == 0`, it's an anagram.

```java
public List<Integer> findAnagrams(String s, String p) {
    List<Integer> res = new ArrayList<>();
    int m = p.length();
    int[] need = new int[26];
    for (char c : p.toCharArray()) need[c - 'a']++;
    int missing = m;

    for (int i = 0; i < s.length(); i++) {
        char in = s.charAt(i);
        if (need[in - 'a'] > 0) missing--;   // this char was needed
        need[in - 'a']--;

        if (i >= m) {                        // remove the char leaving the window
            char out = s.charAt(i - m);
            need[out - 'a']++;
            if (need[out - 'a'] > 0) missing++; // we lost a needed char
        }

        if (missing == 0) res.add(i - m + 1);
    }
    return res;
}
```

**Why the counter trick is important:** Comparing two 26-size arrays each step costs O(26). The counter makes each step O(1).

### Example 3: Maximum points from cards (hidden window)

You take k cards from the two ends. Total is n. Taking k from the ends means **leaving a contiguous middle of size n-k**. So:

> Max points = total − (minimum sum of a fixed window of size n−k)

```java
public int maxScore(int[] cards, int k) {
    int n = cards.length, total = 0;
    for (int x : cards) total += x;
    int w = n - k;
    int sum = 0, minWindow = Integer.MAX_VALUE;
    if (w == 0) return total;
    for (int i = 0; i < n; i++) {
        sum += cards[i];
        if (i >= w) sum -= cards[i - w];
        if (i >= w - 1) minWindow = Math.min(minWindow, sum);
    }
    return total - minWindow;
}
```

**Lesson:** Sometimes the window is on the thing you *don't* pick. Look for "from either end" or "circular".

### Example 4: Sliding window maximum (fixed window + monotonic deque)

Problem: for each window of size k, return the max.

A simple sum can be updated in O(1). A **max cannot**: if the max leaves, you don't know the next max. Fix: keep a deque of indices whose values are in **decreasing** order.

```
a = [1, 3, -1, -3, 5, 3, 6, 7], k = 3

Deque stores indices; values always decrease from front to back.
Front is always the max of the current window.
```

Rules for each new index `i`:
1. Pop from the **front** if that index is outside the window (`<= i-k`).
2. Pop from the **back** while `a[back] <= a[i]` (they can never be max again; `a[i]` is newer and bigger).
3. Push `i` to the back.
4. If the window is full, `a[front]` is the answer.

```java
public int[] maxSlidingWindow(int[] a, int k) {
    int n = a.length;
    int[] res = new int[n - k + 1];
    Deque<Integer> dq = new ArrayDeque<>();   // stores indices

    for (int i = 0; i < n; i++) {
        if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();
        while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();
        dq.offerLast(i);
        if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
    }
    return res;
}
```

Each index is pushed once and popped once, so it's O(n).

---

## Chapter 6: Family 2, Variable window (LONGEST)

This is the most important family. Master this one.

### The mindset: "Expand always, shrink only when broken"

- `right` moves one step at a time. It **adds** an element.
- If the window becomes **invalid**, move `left` forward until it is valid again.
- After fixing, the window is valid. Record `right - left + 1`.

```
Window is a "valid zone" you keep stretching.

   L         R
   [ valid  ] ->  R moves ->  [ valid + new ]
                                  still valid? -> keep, record length
                                  broken?      -> move L until fixed
```

### Template

```java
int longest(int[] a /* or String s */) {
    int left = 0, best = 0;
    // state: sum / map / count / freq ...

    for (int right = 0; right < n; right++) {
        // 1. ADD a[right] to state

        while (/* window is INVALID */) {
            // 2. REMOVE a[left] from state
            left++;
        }

        // 3. window is VALID here
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

### Example 1: Longest substring without repeating characters

- State: count of each char in the window.
- Invalid: some char has count > 1.

```java
public int lengthOfLongestSubstring(String s) {
    int[] cnt = new int[128];
    int left = 0, best = 0;

    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        cnt[c]++;

        while (cnt[c] > 1) {            // duplicate -> shrink
            cnt[s.charAt(left)]--;
            left++;
        }
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

Dry run on `"abcabcbb"`:

```
right=0 'a'  window "a"     len1
right=1 'b'  window "ab"    len2
right=2 'c'  window "abc"   len3  best=3
right=3 'a'  dup! drop 'a' -> "bca"   len3
right=4 'b'  dup! drop 'b' -> "cab"   len3
right=5 'c'  dup! drop 'c' -> "abc"   len3
right=6 'b'  dup! drop a,b -> "cb"    len2
right=7 'b'  dup! drop c,b -> "b"     len1
answer = 3
```

**Optimization (jump left):** store the last index of each char, then do `left = Math.max(left, last[c] + 1)`. This avoids the inner loop. The `while` version is the one you should learn first because it generalizes.

### Example 2: Longest substring with at most K distinct characters

- State: `HashMap<Character,Integer>`.
- Invalid: `map.size() > k`.

```java
public int longestKDistinct(String s, int k) {
    Map<Character, Integer> map = new HashMap<>();
    int left = 0, best = 0;

    for (int right = 0; right < s.length(); right++) {
        map.merge(s.charAt(right), 1, Integer::sum);

        while (map.size() > k) {
            char l = s.charAt(left++);
            if (map.merge(l, -1, Integer::sum) == 0) map.remove(l);  // remove key at 0
        }
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

**Common bug:** forgetting to remove the key when its count hits 0. Then `map.size()` is wrong.

### Example 3: Max consecutive ones III (flip at most k zeros)

Reframe: "Longest window containing **at most k zeros**."

```java
public int longestOnes(int[] a, int k) {
    int left = 0, zeros = 0, best = 0;
    for (int right = 0; right < a.length; right++) {
        if (a[right] == 0) zeros++;
        while (zeros > k) {
            if (a[left] == 0) zeros--;
            left++;
        }
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

**Lesson:** "Flip / replace / delete at most k things" almost always means "longest window containing at most k bad items."

Same idea:
- *Fruit Into Baskets* = longest window with at most 2 distinct values.
- *Longest subarray of 1s after deleting one element* = at most 1 zero, then subtract 1.

### Example 4: Longest repeating character replacement

You can change at most k characters. Make the longest block of one letter.

**Reasoning:** A window is valid if:

```
window length - (count of most frequent char in window) <= k
```

Everything that is not the most frequent char must be replaced.

```java
public int characterReplacement(String s, int k) {
    int[] cnt = new int[26];
    int left = 0, maxFreq = 0, best = 0;

    for (int right = 0; right < s.length(); right++) {
        maxFreq = Math.max(maxFreq, ++cnt[s.charAt(right) - 'A']);

        if (right - left + 1 - maxFreq > k) {    // invalid -> slide by ONE
            cnt[s.charAt(left) - 'A']--;
            left++;
        }
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

**Tricky detail:** `maxFreq` is never decreased when we shrink. That is fine. The window only ever grows when a **new higher maxFreq** appears, and we only care about finding a bigger window. A stale `maxFreq` cannot create a false bigger answer. (This is the "non-shrinking window" trick: the window size never decreases, it just slides.)

---

## Chapter 7: Family 3, Variable window (SHORTEST)

### The mindset flips

- For *longest*: shrink while **invalid**, record **after** the loop.
- For *shortest*: shrink while **valid**, record **inside** the loop.

Why? You want the smallest valid window. Once valid, squeeze it from the left as long as it stays valid. Each squeeze is a candidate answer.

```
expand R until valid  ->  [ L ........ R ]  valid!
shrink L while valid  ->  record each time, until it breaks
then expand R again.
```

### Template

```java
int shortest(int[] a) {
    int left = 0, best = Integer.MAX_VALUE;
    // state

    for (int right = 0; right < n; right++) {
        // 1. ADD a[right]

        while (/* window is VALID */) {
            best = Math.min(best, right - left + 1);   // record INSIDE
            // 2. REMOVE a[left]
            left++;
        }
    }
    return best == Integer.MAX_VALUE ? 0 : best;
}
```

### Example 1: Minimum size subarray sum ≥ target (positives only)

```java
public int minSubArrayLen(int target, int[] a) {
    int left = 0, sum = 0, best = Integer.MAX_VALUE;
    for (int right = 0; right < a.length; right++) {
        sum += a[right];
        while (sum >= target) {
            best = Math.min(best, right - left + 1);
            sum -= a[left++];
        }
    }
    return best == Integer.MAX_VALUE ? 0 : best;
}
```

Dry run: `target=7, a=[2,3,1,2,4,3]`

```
R=0 sum=2
R=1 sum=5
R=2 sum=6
R=3 sum=8 >=7 -> len4 [2,3,1,2], drop 2 -> sum=6
R=4 sum=10 >=7 -> len4 [3,1,2,4] (best=4); drop 3 -> 7 >=7 -> len3 [1,2,4] best=3; drop 1 -> 6
R=5 sum=9 >=7 -> len3 [2,4,3]; drop 2 -> 7 -> len2 [4,3] best=2; drop 4 -> 3
answer = 2
```

### Example 2: Minimum window substring (the classic hard one)

Find the smallest window in `s` that contains all characters of `t` (with counts).

**Thought process:**
- State: `need[c]` = how many of char `c` we still need. It can go negative (extra copies).
- `missing` = total number of needed chars still unmatched.
- Valid: `missing == 0`.

```java
public String minWindow(String s, String t) {
    if (s.length() < t.length()) return "";

    int[] need = new int[128];
    for (char c : t.toCharArray()) need[c]++;
    int missing = t.length();

    int left = 0, bestStart = 0, bestLen = Integer.MAX_VALUE;

    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        if (need[c] > 0) missing--;     // this char helped
        need[c]--;                      // always decrement (extras go negative)

        while (missing == 0) {          // valid -> shrink
            if (right - left + 1 < bestLen) {
                bestLen = right - left + 1;
                bestStart = left;
            }
            char l = s.charAt(left);
            need[l]++;
            if (need[l] > 0) missing++; // we removed a needed char -> invalid again
            left++;
        }
    }
    return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
}
```

Dry run: `s = "ADOBECODEBANC", t = "ABC"`

```
Expand until valid:   ADOBEC           (len 6) valid
Shrink:               DOBEC  -> lost A -> invalid
Expand:               DOBECODEBA       valid (len 10), shrink... 
...
Later:                CODEBA   (len 6)
                      BANC     (len 4)  <- best
Answer: "BANC"
```

**Why `need[c]` going negative is OK:** A negative value means "I have extra of this char." When I remove one extra, `need[l]++` makes it still ≤ 0, so `missing` does not change. Only removing a needed char pushes it above 0.

---

## Chapter 8: Family 4, Counting subarrays

### Idea A: Add `right - left + 1` each step

When the window `[left, right]` is valid, **every subarray ending at `right` and starting between `left` and `right`** is also valid (this needs monotonicity). That's `right - left + 1` subarrays.

```
window [left..right] valid. Subarrays ending at right:
   [right]
   [right-1, right]
   ...
   [left ... right]
=> right - left + 1 of them
```

**Example: Subarray product less than k** (positives)

```java
public int numSubarrayProductLessThanK(int[] a, int k) {
    if (k <= 1) return 0;
    int prod = 1, left = 0, count = 0;
    for (int right = 0; right < a.length; right++) {
        prod *= a[right];
        while (prod >= k) prod /= a[left++];
        count += right - left + 1;
    }
    return count;
}
```

### Idea B: "Exactly K" = atMost(K) − atMost(K−1)

"Exactly K" is **not** monotonic. Adding an element can take you from "exactly K" to "more than K", and removing can break it too. But "**at most** K" is monotonic. So:

```
exactly(K) = atMost(K) - atMost(K - 1)
```

```
atMost(K):   all windows with 0..K
atMost(K-1): all windows with 0..K-1
difference:  windows with exactly K
```

**Example: Subarrays with K different integers**

```java
public int subarraysWithKDistinct(int[] a, int k) {
    return atMost(a, k) - atMost(a, k - 1);
}

private int atMost(int[] a, int k) {
    Map<Integer, Integer> map = new HashMap<>();
    int left = 0, res = 0;
    for (int right = 0; right < a.length; right++) {
        map.merge(a[right], 1, Integer::sum);
        while (map.size() > k) {
            int x = a[left++];
            if (map.merge(x, -1, Integer::sum) == 0) map.remove(x);
        }
        res += right - left + 1;
    }
    return res;
}
```

**Same trick works for:**
- Binary subarrays with sum = goal → `atMost(goal) - atMost(goal-1)`
- Count number of nice subarrays (exactly k odd numbers) → convert odd to 1, even to 0, then same as above.

---

## Chapter 9: Why it works (the proof idea)

### Complexity: why O(n) even with a `while` inside a `for`

- `right` moves n times.
- `left` moves at most n times in total (it never goes back).
- Total pointer moves ≤ 2n.

This is **amortized** analysis. The inner loop doesn't run n times *per* iteration. It runs n times in total across the whole program.

### Correctness: monotonicity

For longest-window problems, the argument is:

> If `[l, r]` is invalid, then `[l-1, r]` (bigger) is also invalid, and so is `[l, r+1]`.

So when `[left, right]` becomes invalid, moving `left` right is the only way to fix it. We never lose a better answer by moving `left` forward.

This is the same reasoning as: "if sum > target with all positives, extending right only makes it worse. Only shrinking left helps."

---

## Chapter 10: When the basic window FAILS

### Case 1: Negative numbers

`Subarray sum = K` with negatives. Adding an element can *decrease* the sum. Then "shrink when too big" is no longer correct.

**Fix: prefix sum + HashMap.**

```
sum(i..j) = prefix[j] - prefix[i-1] = K
=> look for prefix[i-1] = prefix[j] - K
```

```java
public int subarraySum(int[] a, int k) {          // count subarrays with sum == k
    Map<Integer, Integer> seen = new HashMap<>();
    seen.put(0, 1);
    int prefix = 0, count = 0;
    for (int x : a) {
        prefix += x;
        count += seen.getOrDefault(prefix - k, 0);
        seen.merge(prefix, 1, Integer::sum);
    }
    return count;
}
```

### Case 2: Shortest subarray with sum ≥ K, with negatives

Needs a **monotonic deque over prefix sums** (advanced, LeetCode 862). Window logic doesn't work directly because the condition is not monotonic.

### Case 3: The condition is not "window-shaped"

If the answer depends on picking non-adjacent items → DP or greedy, not a window.

**Quick check before using a window:** Can I write `isValid()` so that adding to the window moves it in one direction only? If yes, use a window.

---

## Chapter 11: Pattern cheat sheet (state to keep)

| Problem type | State you store | Valid / invalid check |
|---|---|---|
| Sum with positives | `int sum` | `sum >= target` |
| No duplicates | `int[] cnt` | `cnt[c] > 1` is invalid |
| At most K distinct | `Map` | `map.size() > k` |
| At most K zeros | `int zeros` | `zeros > k` |
| Cover all chars of t | `need[]` + `missing` | `missing == 0` |
| Replace k chars | `cnt[]` + `maxFreq` | `len - maxFreq > k` |
| Window max/min | `Deque<Integer>` | none (fixed size) |
| Product < k | `int prod` | `prod >= k` |

---

## Chapter 12: Step-by-step thinking recipe (use this in interviews)

1. **Say what the window is.** "My window is `[left, right]`, a contiguous range."
2. **Fixed or variable?** Is k given? Or is the length the answer?
3. **Longest, shortest, or count?** This decides where you record the answer.
4. **Define the state.** What do I need to know about the window in O(1)? (sum, map, counter)
5. **Define invalid (or valid).** Write it as one boolean expression.
6. **Write the add step.** What changes when `right` enters?
7. **Write the remove step.** What changes when `left` leaves? It must be the exact reverse of add.
8. **Place the answer update:**
   - longest → after the shrink loop
   - shortest → inside the shrink loop
   - count → `res += right - left + 1`
9. **Check edge cases:** empty input, k = 0, k > n, all same chars, negative numbers.
10. **State complexity:** O(n) time, O(1) or O(k) space.

---

## Chapter 13: Common mistakes

1. **Using `if` instead of `while`** to shrink. Sometimes you must remove many elements, not one.
2. **Remove step doesn't mirror the add step.** Example: forgetting to delete a map key at count 0.
3. **Recording the answer in the wrong place** (longest vs shortest).
4. **Off-by-one in fixed windows.** Use `i >= k` for removal and `i >= k - 1` for answering.
5. **Using a window with negatives** where monotonicity breaks.
6. **Integer overflow** in product windows. Divide carefully, and handle `k <= 1`.
7. **Using `Character` keys in a HashMap** when an `int[128]` or `int[26]` is faster and simpler.
8. **Using `substring()` inside the loop.** It copies. Track `bestStart` and `bestLen` and build the string once at the end.

---

## Chapter 14: Pointer movement picture (all families)

```
FIXED:                 [L....R]  ->  [ L....R]  ->  [  L....R]      (both move together)

VARIABLE (longest):    L R  ->  L  R  ->  L   R  ->   L  R         (R leads, L catches up when broken)
                              stretch   stretch    shrink!

VARIABLE (shortest):   L    R  valid! L++ L++ ...  (squeeze) -> invalid -> R++ again
```

---

## Chapter 15: Practice roadmap (in order)

**Level 1: Fixed window**
- Maximum average subarray I
- Maximum sum of distinct subarrays with length k
- Find all anagrams in a string
- Permutation in string
- Maximum points you can obtain from cards

**Level 2: Variable window (longest)**
- Longest substring without repeating characters
- Longest substring with at most K distinct characters
- Fruit into baskets
- Max consecutive ones III
- Longest repeating character replacement
- Longest subarray of 1s after deleting one element

**Level 3: Variable window (shortest)**
- Minimum size subarray sum
- Minimum window substring
- Smallest range covering elements from K lists (window + heap idea)

**Level 4: Counting**
- Subarray product less than K
- Binary subarrays with sum
- Count number of nice subarrays
- Subarrays with K different integers

**Level 5: Advanced**
- Sliding window maximum (deque)
- Substring with concatenation of all words (many fixed windows, one per offset)
- Sliding window median (two heaps or `TreeMap`)
- Shortest subarray with sum at least K (deque on prefix sums)
- Longest continuous subarray with absolute diff ≤ limit (two deques: max and min)

---

## Chapter 16: One-page summary

```
FIXED   : add a[i]; if (i>=k) remove a[i-k]; if (i>=k-1) answer.
LONGEST : add a[r]; while (invalid) remove a[l++]; ans = max(ans, r-l+1).
SHORTEST: add a[r]; while (valid) { ans = min(ans, r-l+1); remove a[l++]; }
COUNT   : add a[r]; while (invalid) remove a[l++]; res += r-l+1.
EXACTLY K: atMost(K) - atMost(K-1).
NEGATIVES: prefix sum + HashMap (or deque on prefix sums).
WINDOW MAX/MIN: monotonic deque of indices.
```

**Master rule:** Window works when the condition moves in **one direction** as you add elements. Find that direction, define valid/invalid, and the code writes itself.

---

If you want, I can go chapter by chapter with exercises next: for example, give you 3 problems per level and have you write the solution before I show mine. Which level would you like to start with?
