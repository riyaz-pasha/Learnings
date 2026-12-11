# **338. Counting Bits**

**Difficulty:** Easy\
**Pattern:** Dynamic Programming + Bit Manipulation

The key to this problem is recognizing that the number of set bits (`1`s) in a number can be calculated using the answer for a smaller number.

There are two particularly elegant DP approaches:

1. **Remove the lowest set bit:** `ans[i] = ans[i & (i - 1)] + 1`
2. **Remove the last bit:** `ans[i] = ans[i >> 1] + (i & 1)`

Both achieve **O(n) time and O(n) space**.

## **0. Simplify the problem statement**

We are given an integer `n`.

We need to return an array of size `n + 1`, where:

- `ans[0]` = number of set bits in binary representation of `0`.
- `ans[1]` = number of set bits in binary representation of `1`.
- `ans[2]` = number of set bits in binary representation of `2`.
- ...
- `ans[n]` = number of set bits in binary representation of `n`.

A set bit simply means a bit whose value is `1`.

**Example:**

Input:

```
n = 5
```

Binary representations:

| Number | Binary | Number of 1s |
| ------ | ------ | ------------ |
| 0      | 000    | 0            |
| 1      | 001    | 1            |
| 2      | 010    | 1            |
| 3      | 011    | 2            |
| 4      | 100    | 1            |
| 5      | 101    | 2            |

Output:

```
[0, 1, 1, 2, 1, 2]
```

Our objective is to calculate these values efficiently.

## **1. Clarifying questions to ask the interviewer**

1. Can `n` be zero?
   - Yes, according to the constraints. We should return `[0]`.
2. What is the maximum value of `n`?
   - `10^5`. This allows an O(n) solution comfortably.
3. Are built-in bit-counting functions allowed?
   - No. We need to implement the counting ourselves.
4. Do we need to return the count for every number from `0` through `n`?
   - Yes. This is important because we can reuse previously calculated answers.

## **2. Core intuition and mental models**

Before jumping into DP, let's understand the binary patterns.

### **Approach 1: Remove the lowest set bit**

This is probably the most interesting bit manipulation trick in this problem.

Consider:

```
i = 11

Binary representation:

11 = 1011
```

Now perform:

```
i & (i - 1)
```

Let's calculate:

```
i       = 1011
i - 1   = 1010
          ----
AND     = 1010
```

We get:

```
1011 -> 1010
```

Notice something interesting:

`i & (i - 1)`**&#x20;removes exactly one set bit (the rightmost 1).**

Therefore:

```
Number of set bits in i
=
Number of set bits in (i & (i - 1)) + 1
```

Mathematically:

\\[ ans[i] = ans[i \ \\& \ (i-1)] + 1 \\]

For example:

```
i = 11 = 1011

i & (i - 1) = 1010 = 10

ans[11] = ans[10] + 1
         = 2 + 1
         = 3
```

We already know `ans[10]` because we calculate the answers in increasing order.

This gives us a DP solution!

### **Visualize the DP relationship**

For `n = 5`:

```
i = 0
ans[0] = 0

i = 1 = 0001
ans[1] = ans[0] + 1 = 1

i = 2 = 0010
ans[2] = ans[0] + 1 = 1

i = 3 = 0011
ans[3] = ans[2] + 1 = 2

i = 4 = 0100
ans[4] = ans[0] + 1 = 1

i = 5 = 0101
ans[5] = ans[4] + 1 = 2
```

The final array:

```
[0, 1, 1, 2, 1, 2]
```

### **Approach 2: Right shift (remove the last bit)**

There is another beautiful relationship.

Consider the binary representation of a number:

```
i = 13 = 1101
```

Right-shifting by one position:

```
1101 >> 1 = 0110
```

This is equivalent to integer division by 2.

What happens to the number of set bits?

- All bits except the last bit remain.
- The last bit is removed.
- If the last bit was `1`, we must add 1 to the count.
- If the last bit was `0`, we add nothing.

We can retrieve the last bit using:

```
i & 1
```

Therefore:

\\[ ans[i] = ans[i >> 1] + (i \ \\& \ 1) \\]

Example:

```
i = 13 = 1101

i >> 1 = 0110 = 6

i & 1 = 1

ans[13] = ans[6] + 1
```

Since `6 = 110`, it has two set bits.

Therefore:

```
ans[13] = 2 + 1 = 3
```

This is also O(n).

## **3. Edge cases**

| Input    | Expected output     | Reason                      |
| -------- | ------------------- | --------------------------- |
| `n = 0`  | `[0]`               | Zero has no set bits        |
| `n = 1`  | `[0,1]`             | Smallest non-zero input     |
| `n = 2`  | `[0,1,1]`           | Power of two                |
| `n = 7`  | `[0,1,1,2,1,2,2,3]` | Consecutive binary patterns |
| `n = 16` | Counts from 0 to 16 | Multiple powers of two      |

One important observation:

Every power of two has exactly one set bit.

For example:

```
1  = 0001
2  = 0010
4  = 0100
8  = 1000
16 = 10000
```

# **4. All possible solutions (Java 24)**

## **Solution 1: Brute force — Count bits individually**

**Mental model:** For every number from `0` to `n`, independently count how many bits are set.

We can repeatedly check the last bit and right-shift the number.

```java

class Solution {

    public int[] countBits(int n) {

        // We need n + 1 positions because we calculate
        // answers for every number from 0 through n.
        int[] ans = new int[n + 1];

        // Calculate the set-bit count independently
        // for every number.
        for (int i = 0; i <= n; i++) {

            int num = i;
            int count = 0;

            // Process every binary digit.
            while (num > 0) {

                // num & 1 extracts the rightmost bit.
                // If it is 1, increment the count.
                count += num & 1;

                // Remove the rightmost bit.
                num >>= 1;
            }

            ans[i] = count;
        }

        return ans;

        /*
         * TIME COMPLEXITY: O(n log n)
         *
         * For each number i, we inspect its binary digits.
         * A number i requires O(log i) bit operations.
         *
         * Therefore:
         * O(log 1 + log 2 + ... + log n)
         * = O(n log n).
         *
         * SPACE COMPLEXITY: O(n)
         *
         * The output array requires n + 1 integers.
         * Auxiliary space excluding the output: O(1).
         */
    }
}

```

This solution is straightforward, but it recalculates information that we could have reused.

Can we do better?

Yes, using DP.

## **Solution 2: Dynamic Programming — Remove the lowest set bit**

This is one of the optimal solutions.

**Transition:**

```
ans[i] = ans[i & (i - 1)] + 1;
```

```java

class Solution {

    public int[] countBits(int n) {

        int[] ans = new int[n + 1];

        // ans[0] = 0 because binary representation of 0
        // contains no set bits.

        // Calculate answers in increasing order so that
        // the smaller dependent state is already available.
        for (int i = 1; i <= n; i++) {

            // i & (i - 1) removes the rightmost set bit.
            //
            // Therefore, the number of set bits in i is:
            //
            // Number of set bits in the reduced number + 1.
            ans[i] = ans[i & (i - 1)] + 1;
        }

        return ans;

        /*
         * TIME COMPLEXITY: O(n)
         *
         * We iterate from 1 through n exactly once.
         *
         * Inside each iteration:
         * - i & (i - 1) takes O(1).
         * - Array lookup takes O(1).
         * - Addition takes O(1).
         *
         * Total: O(n).
         *
         * SPACE COMPLEXITY: O(n)
         *
         * The DP array stores n + 1 answers.
         * Auxiliary space excluding output: O(1).
         */
    }
}

```

### **Dry run**

Input:

```
n = 5
```

| i | Binary | i & (i - 1) | DP calculation | ans[i] |
| - | ------ | ----------- | -------------- | ------ |
| 0 | 000    | -           | Base case      | 0      |
| 1 | 001    | 000         | ans[0] + 1     | 1      |
| 2 | 010    | 000         | ans[0] + 1     | 1      |
| 3 | 011    | 010         | ans[2] + 1     | 2      |
| 4 | 100    | 000         | ans[0] + 1     | 1      |
| 5 | 101    | 100         | ans[4] + 1     | 2      |

Final result:

```
[0, 1, 1, 2, 1, 2]
```

## **Solution 3: Dynamic Programming — Right shift**

This is arguably the easiest DP solution to remember.

**Transition:**

```
ans[i] = ans[i >> 1] + (i & 1);
```

Why does this work?

Every integer can be represented as:

```
i = 2 * (i / 2) + remainder
```

In binary:

- `i >> 1` removes the last bit.
- `i & 1` tells us whether that removed bit was `0` or `1`.

Therefore, the answer is the count for the shifted number plus the last bit.

```java

class Solution {

    public int[] countBits(int n) {

        int[] ans = new int[n + 1];

        // ans[0] = 0 is our base case.

        for (int i = 1; i <= n; i++) {

            // i >> 1 removes the rightmost binary digit.
            //
            // i & 1 extracts the rightmost binary digit.
            //
            // If the last bit is 1, add one.
            // If the last bit is 0, add zero.
            ans[i] = ans[i >> 1] + (i & 1);
        }

        return ans;

        /*
         * TIME COMPLEXITY: O(n)
         *
         * We process each integer exactly once.
         * Every iteration performs constant-time
         * bitwise operations and an array lookup.
         *
         * SPACE COMPLEXITY: O(n)
         *
         * The output DP array stores n + 1 elements.
         * Auxiliary space excluding output: O(1).
         */
    }
}

```

### **Dry run**

Input:

```
n = 5
```

| i | Binary | i >> 1 | i & 1 | DP calculation | ans[i] |
| - | ------ | ------ | ----- | -------------- | ------ |
| 0 | 000    | -      | -     | Base case      | 0      |
| 1 | 001    | 0      | 1     | ans[0] + 1     | 1      |
| 2 | 010    | 1      | 0     | ans[1] + 0     | 1      |
| 3 | 011    | 1      | 1     | ans[1] + 1     | 2      |
| 4 | 100    | 2      | 0     | ans[2] + 0     | 1      |
| 5 | 101    | 2      | 1     | ans[2] + 1     | 2      |

Final result:

```
[0, 1, 1, 2, 1, 2]
```

## **5. Comparing all approaches**

| Approach            | Time complexity | Space complexity | Key idea                          |
| ------------------- | --------------- | ---------------- | --------------------------------- |
| Brute force         | O(n log n)      | O(n)             | Count every number independently  |
| DP + lowest set bit | O(n)            | O(n)             | Remove rightmost `1`              |
| DP + right shift    | O(n)            | O(n)             | Remove last bit and add its value |

### **Which solution should you use in an interview?**

I would recommend **Solution 2 or Solution 3**.

Both are optimal.

My preference is Solution 3 because the transition is particularly easy to derive:

```
ans[i] = ans[i / 2] + (i % 2);
```

Using bitwise operations:

```
ans[i] = ans[i >> 1] + (i & 1);
```

It directly follows from the fact that dividing a number by two removes its last binary digit.

## **6. Interviewer follow-up questions**

### **Q1. Why is&#x20;**`i & (i - 1)`**&#x20;useful?**

It removes the rightmost set bit from a number.

Example:

```
i       = 1100
i - 1   = 1011
          ----
AND     = 1000
```

Exactly one set bit disappears.

This trick is also useful for:

- Counting set bits.
- Checking whether a number is a power of two.
- Bit manipulation problems.

### **Q2. How do you check whether a number is a power of two?**

A positive power of two contains exactly one set bit.

Therefore:

```
static boolean isPowerOfTwo(int n) {
    return n > 0 && (n & (n - 1)) == 0;
}
```

Examples:

```
8  = 1000 -> true
16 = 10000 -> true
10 = 1010 -> false
```

### **Q3. Can we solve this in a single pass?**

Yes!

Both DP solutions process the array from left to right exactly once.

```
for (int i = 1; i <= n; i++) {
    ans[i] = ans[i >> 1] + (i & 1);
}
```

Each answer is computed using an already calculated answer.

### **Q4. Why can't we use&#x20;**`ans[i - 1] + 1`**?**

Because incrementing a number does not necessarily increase its number of set bits by one.

Example:

```
3 = 011 -> 2 set bits
4 = 100 -> 1 set bit
```

The number of set bits can decrease when incrementing.

We need a relationship that correctly handles binary carry operations.

### **Q5. Can we use recursion with memoization?**

Yes.

We can recursively calculate:

```
ans[i] = ans[i >> 1] + (i & 1);
```

But iterative DP is preferable because:

- No recursion stack.
- No function-call overhead.
- Simpler implementation.
- Naturally computes states in dependency order.

### **Q6. What is the difference between&#x20;**`>>`**&#x20;and&#x20;**`>>>`**&#x20;in Java?**

- `>>` is signed right shift (preserves the sign bit).
- `>>>` is unsigned right shift (fills leading positions with zero).

For this problem, all numbers are non-negative, so either works.

## **7. Final interview takeaway**

Remember these two important bit manipulation identities:

**Identity 1: Remove the lowest set bit**

```
ans[i] = ans[i & (i - 1)] + 1;
```

**Identity 2: Remove the last bit**

```
ans[i] = ans[i >> 1] + (i & 1);
```

Both give:

- **Time:** O(n)
- **Space:** O(n), including the required output array.
- **Passes:** One pass.
- **Technique:** Dynamic Programming + Bit Manipulation.

**My recommended interview submission:**

```java

class Solution {
    public int[] countBits(int n) {

        int[] ans = new int[n + 1];

        for (int i = 1; i <= n; i++) {
            ans[i] = ans[i >> 1] + (i & 1);
        }

        return ans;
    }
}

```

The most important lesson: **Instead of counting the bits of every number independently, reuse the answer of a smaller number by exploiting binary representation.**
