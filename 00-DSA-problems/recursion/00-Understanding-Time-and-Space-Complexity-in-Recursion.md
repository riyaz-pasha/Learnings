# **Understanding Time and Space Complexity in Recursion**

The most important thing to understand is this:

**Don't try to identify a complexity by looking at the recursive code and memorizing a pattern. Build the recursion tree, understand how it grows, and count the work.**

Once you understand that, you can derive whether an algorithm is \\(2^n\\), \\(4^n\\), \\(n^2\\), \\(n!\\), or something else—even when you encounter a recursion pattern you've never seen before.

We'll build this from the beginning and gradually move to interview-level problems.

## **1. First, understand what recursion complexity actually measures**

Consider this function:

```
void print(int n) {
    if (n == 0) {
        return;
    }

    System.out.println(n);
    print(n - 1);
}
```

What happens when `n = 4`?

```
print(4)
   |
print(3)
   |
print(2)
   |
print(1)
   |
print(0)  --> return
```

There are five function calls, including the base case.

The important observations:

- Each call makes exactly one recursive call.
- The input decreases by 1 each time.
- The recursion reaches the base case after approximately `n` steps.
- Each call performs constant work.

Therefore:

- **Time:** \\(O(n)\\), because we perform constant work approximately `n` times.
- **Auxiliary space:** \\(O(n)\\), because approximately `n` function calls are active on the call stack at the deepest point.

Already, we have our first principle:

> For a single-chain recursion, time is approximately the number of calls multiplied by the work done per call. Stack space is determined by the maximum recursion depth.

But things become more interesting when a function makes multiple recursive calls.

## **2. The most important concept: The recursion tree**

Consider:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    solve(n - 1);
    solve(n - 1);
}
```

Notice that each function call creates **two more function calls**.

Let's draw what happens for `n = 3`:

```
                  solve(3)                Level 0: 1 call
                 /        \
          solve(2)        solve(2)         Level 1: 2 calls
           /   \            /   \
      solve(1) solve(1) solve(1) solve(1)  Level 2: 4 calls
        / \      / \      / \      / \
       0   0    0   0    0   0    0   0   Level 3: 8 calls
```

Look at the number of calls at each level:

| Level | Number of calls |
| ----- | --------------- |
| 0     | 1               |
| 1     | 2               |
| 2     | 4               |
| 3     | 8               |
| ...   | ...             |
| n     | \\(2^n\\)       |

The number of calls doubles at every level.

So the total number of calls is:

\\[ 1+2+4+8+\cdots+2^n \\]

Using the geometric-series formula:

\\[ 1+2+4+\cdots+2^n = 2^{n+1}-1 \\]

We ignore constant factors in Big-O:

\\[ \boxed{T(n)=O(2^n)} \\]

This gives us our second principle:

> When every call creates a fixed number of recursive calls, and the recursion depth is proportional to `n`, the total number of calls grows exponentially.

This is where \\(2^n\\), \\(4^n\\), \\(9^n\\), and similar complexities come from.

### **2.1 How do we identify&#x20;**\\(2^n\\)**,&#x20;**\\(4^n\\)**, or&#x20;**\\(9^n\\)**?**

Look at two things:

1. How many recursive calls does each invocation make?
2. How many levels deep does the recursion go?

Assume every recursive call decreases `n` by 1.

| Recursive calls per invocation | Calls at each level     | Total time   |
| ------------------------------ | ----------------------- | ------------ |
| 1                              | \\(1,1,1,1,\ldots\\)    | \\(O(n)\\)   |
| 2                              | \\(1,2,4,8,\ldots\\)    | \\(O(2^n)\\) |
| 3                              | \\(1,3,9,27,\ldots\\)   | \\(O(3^n)\\) |
| 4                              | \\(1,4,16,64,\ldots\\)  | \\(O(4^n)\\) |
| 9                              | \\(1,9,81,729,\ldots\\) | \\(O(9^n)\\) |

In general, if each call makes `b` recursive calls and the depth is proportional to `n`:

\\[ \boxed{T(n)=O(b^n)} \\]

Here, `b` is the branching factor.

**Important:** This is an upper-level pattern, not a rule that says "two recursive calls always means \\(2^n\\)." The input size of each child matters too. We'll examine that distinction shortly.

## **3. Time and space are different: an important distinction**

Let's use the same binary-recursion example:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    solve(n - 1);
    solve(n - 1);
}
```

We already found that there are approximately \\(2^n\\) calls.

So the time complexity is:

\\[ O(2^n) \\]

What about space?

A common mistake is to say \\(O(2^n)\\) because there are \\(2^n\\) calls.

That is incorrect for this normal, sequential recursive implementation.

Look at the execution:

```
solve(3)
   |
   +-- solve(2)
   |      |
   |      +-- solve(1)
   |      |      |
   |      |      +-- solve(0)
   |      |
   |      +-- solve(1)
   |             |
   |             +-- solve(0)
   |
   +-- solve(2)
          |
          +-- solve(1)
          |
          +-- solve(1)
```

The first `solve(2)` finishes completely before the second `solve(2)` starts.

The program doesn't keep every branch's stack frames alive simultaneously.

At the deepest point, the active calls look like this:

```
solve(3)    Active
solve(2)    Active
solve(1)    Active
solve(0)    Active
```

After returning from `solve(0)`, its stack frame is removed.

Therefore:

- **Time:** \\(O(2^n)\\), because we execute exponentially many calls.
- **Auxiliary space:** \\(O(n)\\), because the maximum recursion depth is proportional to `n`.

This is an extremely important interview concept:

> The time complexity counts all the work performed across the entire recursion tree. Stack space counts the maximum number of simultaneously active recursive calls.

For ordinary depth-first recursion, don't multiply stack space by the total number of calls.

## **4. The first major recursion family: Linear recursion**

Linear recursion means each invocation makes one recursive call.

For example:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    solve(n - 1);
}
```

There is one chain of calls:

```
n -> n-1 -> n-2 -> n-3 -> ... -> 0
```

The interesting part is that the work performed inside each invocation can change the time complexity.

### **Case A: Constant work in each call**

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    System.out.println(n);

    solve(n - 1);
}
```

There are `n` calls, and each performs \\(O(1)\\) work.

\\[ T(n)=T(n-1)+O(1) \\]

Expanding:

\\[ \begin{aligned} T(n) &= T(n-1)+1\\\      &= T(n-2)+1+1\\\      &= T(n-3)+1+1+1\\\      &\ldots \end{aligned} \\]

Eventually:

\\[ T(n)=1+1+\cdots+1 \\]

There are `n` terms.

\\[ \boxed{T(n)=O(n)} \\]

### **Case B: A loop of size n in every call**

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    for (int i = 0; i < n; i++) {
        System.out.println(i);
    }

    solve(n - 1);
}
```

Here's the important observation:

The first call executes `n` loop iterations.

The second call executes `n - 1`.

The third executes `n - 2`.

And so on.

```
solve(n)       -> n operations
solve(n-1)     -> n-1 operations
solve(n-2)     -> n-2 operations
solve(n-3)     -> n-3 operations
...
solve(1)       -> 1 operation
```

Total work:

\\[ T(n)=n+(n-1)+(n-2)+\cdots+1 \\]

We know:

\\[ 1+2+\cdots+n=\frac{n(n+1)}{2} \\]

Ignoring constants and lower-order terms:

\\[ \boxed{T(n)=O(n^2)} \\]

### **Case C: A nested loop of size n in every call**

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            // Constant work
        }
    }

    solve(n - 1);
}
```

The nested loops perform \\(O(n^2)\\) work in the first call.

Then \\(O((n-1)^2)\\), then \\(O((n-2)^2)\\), and so on.

\\[ T(n)=n^2+(n-1)^2+\cdots+1^2 \\]

We know the sum of squares is:

\\[ 1^2+2^2+\cdots+n^2 =\frac{n(n+1)(2n+1)}{6} \\]

Therefore:

\\[ \boxed{T(n)=O(n^3)} \\]

### **The general pattern**

For linear recursion:

\\[ T(n)=T(n-1)+O(n^k) \\]

The total work is:

\\[ n^k+(n-1)^k+\cdots+1^k \\]

Which gives:

\\[ \boxed{T(n)=O(n^{k+1})} \\]

Here are the patterns:

| Work inside each call | Recursive depth | Total time   |
| --------------------- | --------------- | ------------ |
| \\(O(1)\\)            | \\(n\\)         | \\(O(n)\\)   |
| \\(O(n)\\)            | \\(n\\)         | \\(O(n^2)\\) |
| \\(O(n^2)\\)          | \\(n\\)         | \\(O(n^3)\\) |
| \\(O(n^3)\\)          | \\(n\\)         | \\(O(n^4)\\) |

**Mental model:** If you have a chain of `n` recursive calls, add the work performed by all those calls. Don't simply look at the loop in the first call.

## **5. The second major family: Fixed branching recursion**

Now consider recursion where every call creates multiple children.

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    solve(n - 1);
    solve(n - 1);
}
```

We saw that this produces \\(O(2^n)\\) calls.

Let's derive the general formula.

Suppose:

- Each call creates `b` recursive calls.
- Each child reduces the input by 1.
- The recursion stops when `n` reaches 0.
- Each invocation does constant additional work.

Then:

```
Level 0:       1
Level 1:       b
Level 2:       b²
Level 3:       b³
...
Level n:       bⁿ
```

Total:

\\[ T(n)=1+b+b^2+b^3+\cdots+b^n \\]

For a constant \\(b>1\\), this geometric series is:

\\[ T(n)=\Theta(b^n) \\]

So:

\\[ \boxed{T(n)=O(b^n)} \\]

Examples:

| Branching factor | Depth   | Time         |
| ---------------- | ------- | ------------ |
| 2                | \\(n\\) | \\(O(2^n)\\) |
| 3                | \\(n\\) | \\(O(3^n)\\) |
| 4                | \\(n\\) | \\(O(4^n)\\) |
| 9                | \\(n\\) | \\(O(9^n)\\) |
| x                | \\(n\\) | \\(O(x^n)\\) |

### **How do we know the branching factor?**

Count the recursive calls made by one invocation.

For example:

```
void solve(int n) {
    if (n <= 0) {
        return;
    }

    solve(n - 1);
    solve(n - 2);
    solve(n - 3);
}
```

Each call makes three recursive calls.

The size decreases by different amounts, but the recursion is still bounded by a depth proportional to `n`.

A simple upper bound is:

\\[ O(3^n) \\]

Why is it an upper bound?

Because no path can be longer than `n` recursive steps, and no node creates more than three children.

But be careful: this doesn't mean every three-branch recursion has an exact complexity of \\(3^n\\). The input-size reduction can make the actual growth smaller.

We'll see that next.

## **6. Very important: Count both branching factor AND input reduction**

This is where many people make mistakes.

Compare these two functions.

**Example A:**

```
void solve(int n) {
    if (n <= 1) {
        return;
    }

    solve(n - 1);
    solve(n - 1);
}
```

**Example B:**

```
void solve(int n) {
    if (n <= 1) {
        return;
    }

    solve(n / 2);
    solve(n / 2);
}
```

Both make two recursive calls.

But their complexity is different!

### **Example A: The input reduces by 1**

```
solve(n)
  /       \
n-1       n-1
```

Each level has twice as many calls, and the recursion depth is approximately `n`.

Therefore:

\\[ \boxed{O(2^n)} \\]

### **Example B: The input reduces by half**

```
solve(n)
  /       \
n/2       n/2
```

The recursion depth is now different:

```
n
n/2
n/4
n/8
n/16
...
1
```

How many times can we divide `n` by 2 before reaching 1?

We solve:

\\[ \frac{n}{2^k}=1 \\]

\\[ 2^k=n \\]

\\[ k=\log_2 n \\]

So the recursion depth is \\(O(\log n)\\), not \\(O(n)\\).

Now count the nodes:

```
Level 0:       1
Level 1:       2
Level 2:       4
Level 3:       8
...
Level log n:   n
```

Total calls:

\\[ 1+2+4+8+\cdots+n \\]

This geometric series sums to \\(O(n)\\).

Therefore:

\\[ \boxed{T(n)=O(n)} \\]

This is an important difference:

| Code pattern            | Branches per call | Input reduction | Time         |
| ----------------------- | ----------------- | --------------- | ------------ |
| `solve(n-1)` twice      | 2                 | Subtract 1      | \\(O(2^n)\\) |
| `solve(n/2)` twice      | 2                 | Divide by 2     | \\(O(n)\\)   |
| `solve(n/2)` four times | 4                 | Divide by 2     | \\(O(n^2)\\) |
| `solve(n/3)` nine times | 9                 | Divide by 3     | \\(O(n^2)\\) |

The general rule for this family is:

\\[ \boxed{T(n)=bT(n/c)+O(1)} \\]

where:

- `b` is the number of recursive calls.
- `c` is how much the problem size is divided by.

The recursion depth is:

\\[ \log_c n \\]

The number of leaves is:

\\[ b^{\log_c n} \\]

Using the logarithm identity:

\\[ b^{\log_c n}=n^{\log_c b} \\]

Therefore:

\\[ \boxed{T(n)=O(n^{\log_c b})} \\]

This is one of the most useful relationships in divide-and-conquer algorithms.

### **Some examples worth understanding**

| Recurrence         | Complexity            | Reason                                 |
| ------------------ | --------------------- | -------------------------------------- |
| \\(2T(n/2)+O(1)\\) | \\(O(n)\\)            | \\(n\\) leaves, constant work per node |
| \\(4T(n/2)+O(1)\\) | \\(O(n^2)\\)          | \\(4^{\log_2 n}=n^2\\) leaves          |
| \\(9T(n/3)+O(1)\\) | \\(O(n^2)\\)          | \\(9^{\log_3 n}=n^2\\) leaves          |
| \\(3T(n/2)+O(1)\\) | \\(O(n^{\log_2 3})\\) | About \\(n^{1.585}\\) leaves           |
| \\(T(n/2)+O(1)\\)  | \\(O(\log n)\\)       | One call per level, logarithmic depth  |

Notice something particularly interesting:

**Four recursive calls do not necessarily mean&#x20;**\\(4^n\\)**.**

If each call reduces the input by half, the depth is logarithmic, and the result may be polynomial instead.

## **7. Divide-and-conquer recursion: How do we get&#x20;**\\(n\log n\\)**,&#x20;**\\(n^2\\)**, etc.?**

So far, we considered recursive calls doing constant work.

But real algorithms often do additional work in each invocation.

Consider:

```
void solve(int n) {
    if (n <= 1) {
        return;
    }

    solve(n / 2);
    solve(n / 2);

    // Do n units of additional work
}
```

We can express this as:

\\[ T(n)=2T(n/2)+O(n) \\]

Let's build the recursion tree.

```
                 n                 Work: n
               /   \
             n/2   n/2              Work: n/2 + n/2 = n
            / \     / \
          n/4 n/4 n/4 n/4           Work: n
             ...
```

Look carefully.

At the root, we perform `n` work.

At the next level, there are two calls, each performing `n/2` work.

Total work at that level:

\\[ 2 \times \frac{n}{2}=n \\]

At the next level:

\\[ 4 \times \frac{n}{4}=n \\]

This continues until the recursion reaches the base case.

We already know the depth is:

\\[ O(\log n) \\]

And every level performs \\(O(n)\\) total work.

Therefore:

\\[ T(n)=n+n+n+\cdots+n \\]

There are approximately \\(\log n\\) levels.

\\[ \boxed{T(n)=O(n\log n)} \\]

This is the same reasoning behind Merge Sort.

### **7.1 What if we have four recursive calls?**

Consider:

```
void solve(int n) {
    if (n <= 1) {
        return;
    }

    solve(n / 2);
    solve(n / 2);
    solve(n / 2);
    solve(n / 2);

    // O(n) additional work
}
```

The recurrence:

\\[ T(n)=4T(n/2)+O(n) \\]

Let's calculate total work at each level.

| Level          | Number of calls | Work per call | Total work |
| -------------- | --------------- | ------------- | ---------- |
| 0              | 1               | n             | n          |
| 1              | 4               | n/2           | 2n         |
| 2              | 16              | n/4           | 4n         |
| 3              | 64              | n/8           | 8n         |
| ...            | ...             | ...           | ...        |
| \\(\log_2 n\\) | \\(n^2\\)       | 1             | \\(n^2\\)  |

Notice how the work doubles at each level.

Total:

\\[ n+2n+4n+8n+\cdots+n^2 \\]

This is a geometric series dominated by its last term.

\\[ \boxed{T(n)=O(n^2)} \\]

### **7.2 What about nine recursive calls?**

Suppose:

\\[ T(n)=9T(n/3)+O(n) \\]

The tree looks like this:

| Level          | Number of calls | Work per call | Total work |
| -------------- | --------------- | ------------- | ---------- |
| 0              | 1               | n             | n          |
| 1              | 9               | n/3           | 3n         |
| 2              | 81              | n/9           | 9n         |
| 3              | 729             | n/27          | 27n        |
| ...            | ...             | ...           | ...        |
| \\(\log_3 n\\) | \\(n^2\\)       | 1             | \\(n^2\\)  |

Again, the last level dominates.

\\[ \boxed{T(n)=O(n^2)} \\]

Do you see the relationship?

Both of these have quadratic complexity:

\\[ 4T(n/2)+O(n) \\]

\\[ 9T(n/3)+O(n) \\]

Although their number of recursive calls and their input reductions are different.

### **7.3 A useful generalization: Work per level**

For a recurrence:

\\[ T(n)=aT(n/b)+f(n) \\]

Think about three quantities:

- Number of levels: approximately \\(\log_b n\\).
- Number of calls at level \\(k\\): \\(a^k\\).
- Work per call at level \\(k\\): \\(f(n/b^k)\\).

Multiply the last two to get the total work at that level:

\\[ W_k=a^k f(n/b^k) \\]

Then add the work across all levels.

This is the underlying intuition behind the Master Theorem.

For your interviews, you don't need to blindly memorize the Master Theorem first. Understand the recursion tree and how work changes at each level. The theorem is simply a shortcut for solving an important family of these trees.

### **7.4 A quick comparison**

| Recurrence           | Time complexity  | Main reason                    |
| -------------------- | ---------------- | ------------------------------ |
| \\(2T(n/2)+O(1)\\)   | \\(O(n)\\)       | Leaves dominate                |
| \\(2T(n/2)+O(n)\\)   | \\(O(n\log n)\\) | Same work per level            |
| \\(4T(n/2)+O(n)\\)   | \\(O(n^2)\\)     | Work grows towards leaves      |
| \\(9T(n/3)+O(n)\\)   | \\(O(n^2)\\)     | Work grows towards leaves      |
| \\(2T(n/2)+O(n^2)\\) | \\(O(n^2)\\)     | Root and upper levels dominate |

## **8. The third major family: Subsets and combinations**

This is one of the most important patterns in DSA recursion and backtracking.

Imagine:

```
Input = [A, B, C]
```

We want to generate all possible subsets.

For every element, we have exactly two decisions:

1. Include it.
2. Don't include it.

Let's build the decision tree.

```
                         []
                    /         \
                Include A    Exclude A
                 /    \         /    \
              AB       A       B      []
             /  \     / \     / \     / \
          ABC   AB   AC  A   BC  B   C   []
```

There are three elements and two choices per element.

Therefore, the number of possible subsets is:

\\[ 2 \times 2 \times 2=2^3=8 \\]

For `n` elements:

\\[ \boxed{\text{Number of subsets}=2^n} \\]

### **8.1 How does the recursion look?**

```
void generateSubsets(
        int index,
        int[] nums,
        List<Integer> current
) {
    if (index == nums.length) {
        // Process current subset
        return;
    }

    // Choice 1: Exclude nums[index]
    generateSubsets(index + 1, nums, current);

    // Choice 2: Include nums[index]
    current.add(nums[index]);

    generateSubsets(index + 1, nums, current);

    // Backtrack
    current.remove(current.size() - 1);
}
```

Let's analyze it.

**Step 1: Branching factor**

Every invocation makes two recursive calls.

\\[ b=2 \\]

**Step 2: Recursion depth**

Every call moves to the next index.

There are `n` elements.

\\[ d=n \\]

**Step 3: Number of calls**

\\[ 2^n \\]

**Step 4: Work per call**

Adding an element, removing an element, and managing the index are \\(O(1)\\) operations.

Therefore:

\\[ \boxed{\text{Time}=O(2^n)} \\]

**Step 5: Auxiliary space**

The deepest path has `n` recursive calls.

The `current` subset can contain at most `n` elements.

\\[ \boxed{\text{Auxiliary space}=O(n)} \\]

But there is an additional consideration.

### **8.2 Why do some subset solutions have&#x20;**\\(O(n2^n)\\)**&#x20;time?**

Suppose we actually store every subset:

```
void generateSubsets(
        int index,
        int[] nums,
        List<Integer> current,
        List<List<Integer>> result
) {
    if (index == nums.length) {
        result.add(new ArrayList<>(current));
        return;
    }

    generateSubsets(index + 1, nums, current, result);

    current.add(nums[index]);

    generateSubsets(index + 1, nums, current, result);

    current.remove(current.size() - 1);
}
```

Look at this operation:

```
result.add(new ArrayList<>(current));
```

It creates a copy of the current subset.

Copying can take up to \\(O(n)\\) time.

And this happens for every one of the \\(2^n\\) subsets.

Therefore:

\\[ \text{Time}=O(n \times 2^n) \\]

The output itself can also contain \\(2^n\\) subsets, each containing up to `n` elements.

\\[ \boxed{\text{Output space}=O(n2^n)} \\]

So we now have three different measurements:

| What are we measuring?                                   | Complexity                    |
| -------------------------------------------------------- | ----------------------------- |
| Exploring the decision tree, with constant work per call | \\(O(2^n)\\)                  |
| Copying each subset into the result                      | \\(O(n2^n)\\) additional time |
| Storing all subsets                                      | \\(O(n2^n)\\) output space    |
| Recursion stack + current subset                         | \\(O(n)\\) auxiliary space    |

This distinction is extremely important when analyzing problems that generate combinations, subsets, paths, or other collections.

**Interview habit:** Whenever you see `result.add(new ArrayList<>(current))`, `new String(current)`, or another copying operation at a leaf, account for the cost of copying.

## **9. The fourth major family: Permutations and factorial complexity**

Now let's generate all permutations of:

```
[A, B, C]
```

Unlike subsets, here we want different orderings.

Possible results:

```
ABC
ACB
BAC
BCA
CAB
CBA
```

There are six permutations.

Why?

For the first position, we have three choices.

For the second position, one element has already been used, so we have two choices.

For the third position, only one choice remains.

Therefore:

\\[ 3\times2\times1=3! \\]

For `n` elements:

\\[ \boxed{\text{Number of permutations}=n!} \\]

### **9.1 Build the recursion tree**

```
First position:        n choices

Second position:       n - 1 choices

Third position:        n - 2 choices

Fourth position:       n - 3 choices

...

Last position:         1 choice
```

The number of leaves is:

\\[ n(n-1)(n-2)\cdots 1 \\]

\\[ =n! \\]

This is where factorial complexity comes from.

### **9.2 Java implementation**

One common implementation uses swapping:

```
void generatePermutations(int[] nums, int index) {
    if (index == nums.length) {
        // Process permutation
        return;
    }

    for (int i = index; i < nums.length; i++) {

        // Put nums[i] in the current position
        swap(nums, index, i);

        generatePermutations(nums, index + 1);

        // Restore the original arrangement
        swap(nums, index, i);
    }
}
```

Let's understand the code rather than memorizing its complexity.

At the first position, the loop executes `n` times.

At the next position, each branch has `n - 1` remaining choices.

At the next position, each has `n - 2` choices.

And so on.

This generates:

\\[ n! \\]

complete permutations.

The total number of recursive-tree nodes is:

\\[ 1+n+n(n-1)+n(n-1)(n-2)+\cdots+n! \\]

This sum is also \\(O(n!)\\).

The implementation uses constant work for each tree edge, so its running time, excluding result copying or expensive leaf processing, is:

\\[ \boxed{O(n!)} \\]

Its auxiliary stack and input-array usage are:

\\[ \boxed{O(n)} \\]

### **9.3 Then where does&#x20;**\\(n \times n!\\)**&#x20;come from?**

This is a particularly important complexity to understand.

Imagine we want to store every generated permutation:

```
void generatePermutations(int[] nums, int index,
                          List<List<Integer>> result) {
    if (index == nums.length) {

        List<Integer> permutation = new ArrayList<>();

        for (int num : nums) {
            permutation.add(num);
        }

        result.add(permutation);
        return;
    }

    for (int i = index; i < nums.length; i++) {
        swap(nums, index, i);

        generatePermutations(nums, index + 1, result);

        swap(nums, index, i);
    }
}
```

We have:

- \\(n!\\) permutations.
- Each permutation contains `n` elements.
- Each permutation requires \\(O(n)\\) work to copy.

Therefore:

\\[ \text{Time}=n!\times O(n) \\]

\\[ \boxed{\text{Time}=O(n\times n!)} \\]

Storing the complete output also requires:

\\[ \boxed{\text{Output space}=O(n\times n!)} \\]

This explains a very common source of confusion:

| Situation                                                                     | Time complexity                  |
| ----------------------------------------------------------------------------- | -------------------------------- |
| Generate permutations in-place without copying or processing each full result | \\(O(n!)\\)                      |
| Generate and copy all permutations into a result list                         | \\(O(n\times n!)\\)              |
| Store all permutations                                                        | \\(O(n\times n!)\\) output space |

The same factorial recursion can have different measured complexities depending on what you do at each leaf.

### **9.4 Why permutations give&#x20;**\\(n!\\)**, not&#x20;**\\(n^n\\)

This distinction is worth understanding.

Imagine filling `n` positions.

**Case A: Repetition is allowed.**

Each position has `n` choices.

```
Position 1: n choices
Position 2: n choices
Position 3: n choices
...
```

Total:

\\[ n\times n\times\cdots\times n=n^n \\]

**Case B: Repetition is not allowed.**

Once an element is used, it cannot be selected again.

```
Position 1: n choices
Position 2: n-1 choices
Position 3: n-2 choices
...
```

Total:

\\[ n(n-1)(n-2)\cdots1=n! \\]

So remember the reasoning, not the formula:

- Same number of choices at every level: often \\(n^n\\).
- Number of choices decreases by one at each level: often \\(n!\\).

## **10. A general way to recognize exponential, factorial, and polynomial complexity**

Let's put what we've learned together.

| Recursion pattern                            | How the choices grow                   | Typical complexity |
| -------------------------------------------- | -------------------------------------- | ------------------ |
| One recursive call, depth `n`                | `1` per level                          | \\(O(n)\\)         |
| Two recursive calls, depth `n`               | \\(1,2,4,8,\ldots\\)                   | \\(O(2^n)\\)       |
| Four recursive calls, depth `n`              | \\(1,4,16,64,\ldots\\)                 | \\(O(4^n)\\)       |
| x recursive calls, depth `n`                 | \\(1,x,x^2,\ldots\\)                   | \\(O(x^n)\\)       |
| `n` choices, then `n-1`, etc.                | \\(n,n(n-1),\ldots\\)                  | \\(O(n!)\\)        |
| `n` choices at every one of `n` levels       | \\(n,n^2,\ldots\\)                     | \\(O(n^n)\\)       |
| One call with input halved                   | One call per level                     | \\(O(\log n)\\)    |
| Two calls with input halved                  | Doubles per level, \\(\log n\\) levels | \\(O(n)\\)         |
| Linear recursion, \\(O(n)\\) work per call   | Sum \\(n+(n-1)+\cdots+1\\)             | \\(O(n^2)\\)       |
| Linear recursion, \\(O(n^2)\\) work per call | Sum of squares                         | \\(O(n^3)\\)       |

One qualification: these are patterns under the assumptions described in each row. For example, actual pruning, varying input sizes, or additional work at every node can change the result.

## **11. An important exception: Fibonacci recursion**

Consider the famous Fibonacci implementation:

```
int fib(int n) {
    if (n <= 1) {
        return n;
    }

    return fib(n - 1) + fib(n - 2);
}
```

It makes two recursive calls:

```
fib(n)
  /     \
n-1     n-2
```

You might immediately say \\(O(2^n)\\).

That is a valid upper bound, but it isn't the tightest complexity.

Why?

Because the two recursive calls don't both reduce the input by exactly 1.

Let's look at the recurrence:

\\[ T(n)=T(n-1)+T(n-2)+O(1) \\]

The recursion tree grows approximately as follows:

```
                       fib(5)
                     /        \
                 fib(4)       fib(3)
                /    \        /    \
            fib(3) fib(2)  fib(2) fib(1)
              ...
```

Notice that the same subproblems appear multiple times.

For example, `fib(3)` gets calculated more than once.

The exact asymptotic time complexity is:

\\[ \boxed{T(n)=\Theta(\phi^n)} \\]

where:

\\[ \phi=\frac{1+\sqrt{5}}{2}\approx1.618 \\]

So it is exponential, but grows more slowly than \\(2^n\\).

For most practical discussions, you will also see \\(O(2^n)\\) used as a simpler upper bound.

**What about space?**

The deepest chain can look like:

```
fib(n)
  -> fib(n-1)
      -> fib(n-2)
          -> fib(n-3)
              -> ...
```

Its depth is \\(O(n)\\).

Therefore:

\\[ \boxed{\text{Space}=O(n)} \\]

### **11.1 What changes when we use memoization?**

Consider:

```
int fib(int n, int[] dp) {
    if (n <= 1) {
        return n;
    }

    if (dp[n] != -1) {
        return dp[n];
    }

    return dp[n] =
            fib(n - 1, dp) + fib(n - 2, dp);
}
```

Previously, we repeatedly calculated the same values:

```
fib(5)
  |
  +-- fib(4)
  |     |
  |     +-- fib(3)
  |     |     |
  |     |     +-- fib(2)
  |     |     +-- fib(1)
  |     |
  |     +-- fib(2)  <-- Already calculated!
  |
  +-- fib(3)        <-- Already calculated!
```

Memoization ensures that each distinct value of `fib(n)` is computed only once.

There are only `n` relevant subproblems:

```
fib(0)
fib(1)
fib(2)
fib(3)
...
fib(n)
```

Each subproblem requires constant additional work, assuming array lookup and addition are constant-time.

Therefore:

\\[ \boxed{\text{Time}=O(n)} \\]

The DP array requires \\(O(n)\\) space, and the recursion stack requires \\(O(n)\\) space.

\\[ \boxed{\text{Space}=O(n)} \\]

This gives us another extremely useful principle:

> For recursive DP with memoization, count the number of distinct states, not the number of recursive calls that would occur without memoization.

The general approach is:

\\[ \boxed{\text{Time}= \text{Number of unique states} \times \text{Work per state}} \\]

If every state has several transitions, account for those transitions in the work per state.

For example, if there are \\(n\\) states and each state examines \\(n\\) possible transitions:

\\[ O(n\times n)=O(n^2) \\]

This way of thinking is useful for top-down dynamic programming, not just Fibonacci.

## **12. Another important exception: Tree recursion**

Consider a binary tree with `n` nodes.

We want to visit every node:

```
void traverse(TreeNode root) {
    if (root == null) {
        return;
    }

    traverse(root.left);
    traverse(root.right);

    System.out.println(root.val);
}
```

Every non-null node makes two recursive calls.

Should the time complexity be \\(O(2^n)\\)?

No!

Why?

Because these two recursive calls process two different parts of the original tree.

They don't each process a problem of size `n - 1`.

Instead:

```
                 Original tree (n nodes)
                     /          \
              Left subtree    Right subtree
                 (L)              (R)
```

The number of nodes satisfies:

\\[ n=1+L+R \\]

Every node is visited exactly once.

Therefore:

\\[ T(n)=T(L)+T(R)+O(1) \\]

If we add the work over all nodes, we get:

\\[ \boxed{\text{Time}=O(n)} \\]

This is a very important example because it demonstrates why simply counting recursive calls can be misleading.

There are two recursive calls, but the total input consists of only `n` nodes, and each one is processed once.

### **What about space?**

Here, space depends on the height of the tree.

Let the height be `h`.

At the deepest point of traversal, at most `h` recursive calls are active.

Therefore:

\\[ \boxed{\text{Stack space}=O(h)} \\]

Two examples:

**Balanced tree:**

\\[ h=O(\log n) \\]

So stack space is \\(O(\log n)\\).

**Completely skewed tree:**

```
1
 \
  2
   \
    3
     \
      4
       \
        5
```

Here:

\\[ h=O(n) \\]

So stack space is \\(O(n)\\).

This is why, when you see recursive tree algorithms, you should identify the tree height rather than automatically assuming \\(O(n)\\) or \\(O(\log n)\\) stack space.

## **13. What about backtracking and pruning?**

Consider a backtracking problem where each level offers two choices:

```
void solve(int index, int n) {
    if (index == n) {
        return;
    }

    solve(index + 1, n);

    // Some condition may decide whether to continue
    solve(index + 1, n);
}
```

Without pruning, the recursion tree has approximately \\(2^n\\) nodes.

So:

\\[ O(2^n) \\]

Now imagine that the algorithm checks a condition before exploring a branch:

```
if (isPromising()) {
    solve(index + 1, n);
}
```

Some branches may not be explored.

The actual number of calls can become significantly smaller.

But here's the interview rule:

**Do not assume pruning changes the worst-case complexity unless you can prove a bound on how many branches can survive.**

For example:

- The input might allow nearly every branch to survive.
- Some inputs might allow aggressive pruning.
- Other inputs might force the algorithm to explore nearly the entire tree.

So if you cannot establish a stronger bound, use the worst-case recursion tree without pruning.

You can describe the practical behavior as often much faster, while keeping the worst-case complexity exponential.

## **14. Now let's master recursive space complexity**

This is probably the second biggest source of confusion after time complexity.

We need to understand exactly what occupies memory while recursion executes.

There are four things to consider:

1. The recursion stack.
2. Local variables and objects created inside each invocation.
3. Shared data structures used by the recursion.
4. Results or intermediate values retained after recursive calls return.

### **14.1 Stack space: Maximum recursion depth**

Consider:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    solve(n - 1);
}
```

The calls are:

```
solve(5)
solve(4)
solve(3)
solve(2)
solve(1)
solve(0)
```

At maximum depth, there are approximately `n` active stack frames.

Each frame contains some information such as:

- Function arguments.
- Local variables.
- Return address.
- Other execution bookkeeping.

Assuming constant-sized information per frame:

\\[ \boxed{\text{Stack space}=O(n)} \\]

### **14.2 Multiple recursive calls do not automatically multiply stack space**

Consider again:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    solve(n - 1);
    solve(n - 1);
}
```

Time:

\\[ O(2^n) \\]

Stack:

\\[ O(n) \\]

Why?

Because the first recursive call returns before the second starts.

The maximum active stack follows one path from root to leaf.

This is true for normal sequential depth-first recursion.

### **14.3 Recursive depth of log n**

Consider binary search:

```
int binarySearch(int[] nums, int target, int left, int right) {
    if (left > right) {
        return -1;
    }

    int mid = left + (right - left) / 2;

    if (nums[mid] == target) {
        return mid;
    }

    if (target < nums[mid]) {
        return binarySearch(nums, target, left, mid - 1);
    }

    return binarySearch(nums, target, mid + 1, right);
}
```

At each level, we discard half the input.

The recursion depth is:

\\[ O(\log n) \\]

There is only one recursive call per invocation.

Therefore:

- Time: \\(O(\log n)\\)
- Stack space: \\(O(\log n)\\)

### **14.4 What if every recursive frame creates an array?**

Now consider:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    int[] arr = new int[n];

    solve(n - 1);
}
```

This is an important and slightly more advanced case.

Look at what happens:

```
solve(5) creates array of size 5
   |
solve(4) creates array of size 4
   |
solve(3) creates array of size 3
   |
solve(2) creates array of size 2
   |
solve(1) creates array of size 1
```

At the deepest point, all these arrays are still reachable through their active stack frames.

Total memory:

\\[ 5+4+3+2+1 \\]

For general `n`:

\\[ n+(n-1)+\cdots+1 \\]

Therefore:

\\[ \boxed{\text{Space}=O(n^2)} \\]

This is different from merely creating one array of size `n` and sharing it among all recursive calls.

### **14.5 Shared data structure versus a new copy at every level**

Compare the following:

**Approach A: One shared array**

```
void solve(int index, int[] nums, int[] current) {
    if (index == nums.length) {
        return;
    }

    current[index] = nums[index];

    solve(index + 1, nums, current);
}
```

There is:

- One array of size `n`.
- A recursion stack of depth `n`.

Total auxiliary space:

\\[ O(n)+O(n)=\boxed{O(n)} \\]

**Approach B: Copy the array at every level**

```
void solve(int index, int[] nums) {
    if (index == nums.length) {
        return;
    }

    int[] current = Arrays.copyOf(nums, index + 1);

    solve(index + 1, nums);
}
```

Assuming every new copy has size proportional to the current depth, and older copies remain live during the deeper call, the peak memory is:

\\[ 1+2+3+\cdots+n \\]

Therefore:

\\[ \boxed{O(n^2)} \\]

This is why you should pay attention to whether a recursive implementation:

- Modifies one shared structure and backtracks.
- Creates new copies at every level.
- Keeps the results of child calls in memory.

### **14.6 A practical space-complexity checklist**

| What happens in recursion?                                  | Space to account for |
| ----------------------------------------------------------- | -------------------- |
| Stack depth is `n`, constant local state                    | \\(O(n)\\)           |
| Stack depth is \\(\log n\\), constant local state           | \\(O(\log n)\\)      |
| Shared array/list of size `n`                               | \\(O(n)\\)           |
| Every active frame holds an array proportional to its depth | \\(O(n^2)\\)         |
| Memoization table with `n` states                           | \\(O(n)\\)           |
| Result stores \\(2^n\\) subsets of up to `n` elements       | \\(O(n2^n)\\)        |
| Result stores all `n!` permutations                         | \\(O(n \times n!)\\) |

**Remember:** Always distinguish auxiliary space from output space.

In interviews, a good answer is to state both when output is being generated:

- Auxiliary space: memory needed by the algorithm apart from the returned output.
- Output space: memory occupied by the results themselves.

Some interviewers ask for total space, so explicitly mention which convention you're using.

## **15. More advanced: What if each level does different amounts of work?**

There is one more subtlety worth understanding.

Consider:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    for (int i = 0; i < n; i++) {
        // O(1) work
    }

    solve(n - 1);
    solve(n - 1);
}
```

You might think:

- There are \\(O(2^n)\\) calls.
- Each call performs \\(O(n)\\) work.
- Therefore, time must be \\(O(n2^n)\\).

That's a valid upper bound, but it isn't tight.

Why?

Because the work at each level decreases as the input gets smaller.

Let's calculate it.

| Level | Number of calls | Work per call | Total work    |
| ----- | --------------- | ------------- | ------------- |
| 0     | 1               | n             | n             |
| 1     | 2               | n-1           | \\(2(n-1)\\)  |
| 2     | 4               | n-2           | \\(4(n-2)\\)  |
| 3     | 8               | n-3           | \\(8(n-3)\\)  |
| ...   | ...             | ...           | ...           |
| n-1   | \\(2^{n-1}\\)   | 1             | \\(2^{n-1}\\) |

Total:

\\[ T(n)=n+2(n-1)+4(n-2)+\cdots+2^{n-1} \\]

The final levels have exponentially many calls, and each call performs constant work.

The total is:

\\[ \boxed{T(n)=\Theta(2^n)} \\]

The lesson:

> Don't always multiply the maximum cost of one invocation by the maximum number of invocations. Work out how the cost changes at each level.

For example, compare these two scenarios:

**Scenario A:** Every call scans the original input array, whose size remains `n`.

\\[ \text{Time}=O(n2^n) \\]

**Scenario B:** Every call scans a subproblem that decreases from `n` to `n-1`, `n-2`, etc.

\\[ \text{Time}=O(2^n) \\]

The actual cost depends on what the function does and what data it processes.

## **16. Common DSA recursion templates and how to analyze them**

Let's connect the theory to the patterns you'll encounter while solving LeetCode and other interview problems.

### **Template 1: Simple recursion / Linear recursion**

Example problems:

- Factorial.
- Sum of an array.
- Reverse a string.
- Find an element.
- Calculate the sum of numbers.

Typical structure:

```
void solve(int n) {
    if (baseCondition) {
        return;
    }

    // Some work

    solve(n - 1);
}
```

Typical recurrence:

\\[ T(n)=T(n-1)+f(n) \\]

If `f(n)` is constant:

- Time: \\(O(n)\\)
- Stack: \\(O(n)\\)

If `f(n)` is \\(O(n)\\):

- Time: \\(O(n^2)\\)
- Stack: \\(O(n)\\)

### **Template 2: Divide and conquer**

Example problems:

- Binary Search.
- Merge Sort.
- Quick Sort.
- Find maximum or minimum.
- Search in recursively divided regions.

Typical structure:

```
void solve(int n) {
    if (n <= 1) {
        return;
    }

    solve(n / 2);

    // Maybe additional work
}
```

For binary search:

\\[ T(n)=T(n/2)+O(1) \\]

- Time: \\(O(\log n)\\)
- Stack: \\(O(\log n)\\)

For merge sort:

\\[ T(n)=2T(n/2)+O(n) \\]

- Time: \\(O(n\log n)\\)
- Stack: \\(O(\log n)\\), excluding the merge buffer.
- Auxiliary array used for merging: typically \\(O(n)\\).

**Important Quick Sort comparison:**

When partitions are balanced:

\\[ T(n)=2T(n/2)+O(n) \\]

Time: \\(O(n\log n)\\).

When partitions are extremely unbalanced:

\\[ T(n)=T(n-1)+O(n) \\]

Time: \\(O(n^2)\\).

The recursive algorithm's behavior depends on how the input is split, not merely on the fact that it uses recursion.

### **Template 3: Multiple recursive calls with decreasing input**

Example problems:

- Fibonacci.
- Staircase problem.
- Some recursive counting problems.
- Recursive path counting.

Typical structure:

```
int solve(int n) {
    if (n <= 1) {
        return 1;
    }

    return solve(n - 1) + solve(n - 2);
}
```

Recurrence:

\\[ T(n)=T(n-1)+T(n-2)+O(1) \\]

For Fibonacci-style recursion:

- Time: \\(\Theta(1.618^n)\\).
- Stack: \\(O(n)\\).

Don't automatically assume the tight complexity is \\(2^n\\). Analyze the actual reductions.

### **Template 4: Include / Exclude (Subsets)**

Example problems:

- Subsets.
- Power set.
- Generate all binary strings.
- Select or don't select elements.
- Some partition problems.

Typical structure:

```
void solve(int index) {
    if (index == n) {
        return;
    }

    // Don't select
    solve(index + 1);

    // Select
    solve(index + 1);
}
```

At every index, there are two choices.

\\[ \text{Time}=O(2^n) \\]

Stack space:

\\[ O(n) \\]

When storing complete results, account for the copying and output memory.

### **Template 5: Permutations**

Example problems:

- Generate all permutations.
- Arrange characters.
- Arrange numbers without repetition.
- Assign distinct items to positions.

Typical decision structure:

```
void solve(int index) {
    for (int i = index; i < n; i++) {
        // Choose an unused element
        solve(index + 1);
        // Undo choice
    }
}
```

Choices per level:

\\[ n,\ n-1,\ n-2,\ \ldots,\ 1 \\]

Time for in-place generation without copying:

\\[ O(n!) \\]

Time for storing complete permutations:

\\[ O(n\times n!) \\]

Stack space:

\\[ O(n) \\]

### **Template 6: Tree recursion**

Example problems:

- Tree traversal.
- Calculate height.
- Invert a binary tree.
- Find a path.
- Calculate diameter.
- Validate a BST.

Typical structure:

```
void solve(TreeNode root) {
    if (root == null) {
        return;
    }

    solve(root.left);
    solve(root.right);

    // Process current node
}
```

The key is that the left and right recursive calls process separate subtrees.

For visiting all nodes:

\\[ \text{Time}=O(n) \\]

Stack:

\\[ O(h) \\]

Where `h` is the height of the tree.

### **Template 7: Recursive DP / Memoization**

Example problems:

- Fibonacci with memoization.
- Climbing stairs.
- Minimum cost paths.
- Knapsack.
- DP on strings.
- DP on trees.

Typical structure:

```
int solve(int state) {
    if (baseCondition) {
        return answer;
    }

    if (memo.containsKey(state)) {
        return memo.get(state);
    }

    // Calculate using smaller states

    memo.put(state, answer);

    return answer;
}
```

The important things to identify are:

- How many unique states exist?
- How much work does each state perform?
- How much memory does the memoization table occupy?

For example:

\\[ \text{Time}=O(\text{Unique states}\times\text{Transitions per state}) \\]

Memoization may dramatically reduce an exponential recursion tree to a polynomial number of distinct computations.

## **17. A systematic process to use in interviews**

Now let's turn everything into a procedure you can apply to unfamiliar code.

Whenever you encounter a recursive algorithm, follow these steps.

### **Step 1: Identify the input size**

Determine what `n` represents.

It might be:

- Array length.
- String length.
- Number of nodes.
- Number of rows.
- Target sum.
- Number of decisions.
- Tree height.

Don't assume every problem's `n` is simply the array length.

### **Step 2: Identify the recursive calls**

Ask:

How many recursive calls does one invocation make?

```
solve(n - 1);                 // 1 call
```

```
solve(n - 1);
solve(n - 1);                 // 2 calls
```

```
solve(n - 1);
solve(n - 2);
solve(n - 3);                 // 3 calls
```

Also check whether calls are made inside a loop.

For example:

```
for (int i = 0; i < n; i++) {
    solve(n - 1);
}
```

This creates `n` recursive calls, not one.

### **Step 3: Determine how the input changes**

This is just as important as counting calls.

For every recursive call, identify:

- Does the input decrease by 1?
- Does it decrease by 2?
- Is it divided by 2?
- Is it divided by 3?
- Does the problem split into left and right halves?
- Does the remaining number of choices decrease?
- Does the recursion move to the next index?

### **Step 4: Determine the recursion depth**

Ask:

How many times can we keep following a recursive path before reaching the base case?

Typical cases:

| Input change             | Approximate depth   |
| ------------------------ | ------------------- |
| `n - 1`                  | \\(n\\)             |
| `n - 2`                  | \\(n/2\\)           |
| `n / 2`                  | \\(\log n\\)        |
| `n / 3`                  | \\(\log_3 n\\)      |
| Move through a tree      | Tree height \\(h\\) |
| Move through `n` indices | \\(n\\)             |

For branching algorithms, use the longest relevant path for maximum recursion depth.

### **Step 5: Calculate how many calls exist**

Now think level by level.

Questions:

- How many nodes exist at the first level?
- How many at the second?
- How many at the third?
- How does that pattern continue?
- Are the choices constant or decreasing?

For example:

```
1 -> 2 -> 4 -> 8 -> ...
```

means exponential growth.

```
1 -> 3 -> 9 -> 27 -> ...
```

means exponential growth with branching factor 3.

```
n -> n(n-1) -> n(n-1)(n-2) -> ...
```

means factorial growth.

For divide-and-conquer, count work per level rather than assuming the depth alone determines the total.

### **Step 6: Calculate work per invocation**

Check what happens outside recursive calls.

Is there:

- Constant work?
- A single loop?
- Nested loops?
- Array copying?
- Sorting?
- String concatenation?
- A database or external operation?

Don't ignore these operations.

For example:

```
void solve(int n) {
    if (n == 0) {
        return;
    }

    for (int i = 0; i < n; i++) {
        // O(1)
    }

    solve(n - 1);
}
```

This isn't simply \\(O(n)\\).

There is \\(O(n)\\) work at each of approximately `n` levels.

Total:

\\[ n+(n-1)+\cdots+1=O(n^2) \\]

### **Step 7: Calculate total time**

Use one of these approaches:

**For a simple recursion tree:**

\\[ \text{Total time}\approx \text{Total number of invocations}\times \text{Work per invocation} \\]

Use this directly when the work per invocation is uniformly bounded.

**For varying work:**

\\[ \text{Total time}= \sum\_{\text{all levels}} \text{Total work at that level} \\]

**For memoized recursion:**

\\[ \text{Total time}= \text{Number of unique states} \times \text{Work per state} \\]

### **Step 8: Independently calculate space**

Do not derive space by looking at the time complexity.

Ask:

1. What's the maximum recursion depth?
2. How much memory does each active stack frame use?
3. Are we creating new arrays, lists, or strings at every level?
4. Are those objects still alive during deeper calls?
5. Are we using a shared data structure?
6. Are we storing results or a memoization table?

This will give you a much more accurate space-complexity answer.

## **18. Test your understanding with these examples**

Let's practice deriving the complexities instead of memorizing them.

Try to predict the answer before reading the explanation.

### **Example 1: One recursive call, constant work**

```
void solve(int n) {
    if (n <= 0) return;

    solve(n - 1);
}
```

**Reasoning:**

- One recursive call per invocation.
- Input decreases by 1.
- Depth is `n`.
- Constant work per invocation.

Answer:

\\[ \boxed{\text{Time}=O(n),\quad \text{Space}=O(n)} \\]

### **Example 2: Two recursive calls, input decreases by 1**

```
void solve(int n) {
    if (n <= 0) return;

    solve(n - 1);
    solve(n - 1);
}
```

**Reasoning:**

- Two calls per invocation.
- Depth is `n`.
- Number of calls doubles at every level.

Answer:

\\[ \boxed{\text{Time}=O(2^n),\quad \text{Space}=O(n)} \\]

### **Example 3: Two recursive calls, input halves**

```
void solve(int n) {
    if (n <= 1) return;

    solve(n / 2);
    solve(n / 2);
}
```

**Reasoning:**

- Two calls per invocation.
- Depth is \\(\log n\\).
- Number of calls at the last level is approximately `n`.
- Total nodes form a geometric series.

Answer:

\\[ \boxed{\text{Time}=O(n),\quad \text{Space}=O(\log n)} \\]

### **Example 4: One recursive call, but a loop**

```
void solve(int n) {
    if (n <= 0) return;

    for (int i = 0; i < n; i++) {
        // Constant work
    }

    solve(n - 1);
}
```

**Reasoning:**

- One call per invocation.
- Depth is `n`.
- Work reduces from `n` to `1`.

\\[ n+(n-1)+\cdots+1 \\]

Answer:

\\[ \boxed{\text{Time}=O(n^2),\quad \text{Space}=O(n)} \\]

### **Example 5: Three recursive calls, input decreases differently**

```
void solve(int n) {
    if (n <= 0) return;

    solve(n - 1);
    solve(n - 2);
    solve(n - 3);
}
```

**Reasoning:**

- Maximum three children per invocation.
- Maximum depth is proportional to `n`.
- Therefore, \\(O(3^n)\\) is a valid upper bound.
- The actual complexity can be tighter because the children have different sizes.

Answer:

\\[ \boxed{\text{Time}=O(3^n)\text{ (upper bound)},\quad \text{Space}=O(n)} \\]

### **Example 6: Two recursive calls on separate tree subproblems**

```
void solve(TreeNode root) {
    if (root == null) return;

    solve(root.left);
    solve(root.right);
}
```

**Reasoning:**

- Every node gets visited once.
- The left and right subtrees are disjoint.
- Total work is proportional to the number of nodes.

Answer:

\\[ \boxed{\text{Time}=O(n),\quad \text{Space}=O(h)} \\]

Where `h` is the tree height.

## **19. Common mistakes to avoid in interviews**

These are the mistakes I would pay particular attention to.

| Mistake                                                      | Correct way of thinking                                       |
| ------------------------------------------------------------ | ------------------------------------------------------------- |
| Two recursive calls means \\(O(2^n)\\)                       | Check how the input size changes in both calls.               |
| More recursive calls always mean more exponential complexity | Check whether the calls process disjoint parts of the input.  |
| \\(O(2^n)\\) time means \\(O(2^n)\\) space                   | Stack space depends on maximum active recursion depth.        |
| Every permutation algorithm is \\(O(n!)\\)                   | Copying every permutation can make time \\(O(n \times n!)\\). |
| Every subset algorithm is \\(O(2^n)\\)                       | Copying and storing subsets can cost \\(O(n2^n)\\).           |
| Recursion with a loop of size `n` is always \\(O(n^2)\\)     | Check whether there are multiple recursive branches.          |
| Memoized Fibonacci is exponential                            | Count distinct states after memoization.                      |
| Pruning always makes backtracking polynomial                 | Consider the worst-case number of surviving branches.         |
| Tree recursion with two calls is exponential                 | The two calls may process disjoint subtrees.                  |

One Java-specific detail: **don't assume tail recursion automatically uses constant stack space.** Java does not guarantee tail-call elimination. For complexity analysis, assume recursive calls consume stack frames unless the algorithm is explicitly implemented iteratively.

## **20. The mental model I want you to develop**

Whenever you encounter recursion, visualize this:

```
                 Recursive function
                         |
              How many child calls?
                         |
              How does input change?
                         |
              How deep can it go?
                         |
                Recursion tree
                         |
             Count calls per level
                         |
             Work done at each call
                         |
             Sum work across levels
                         |
                    TIME
```

Then independently analyze space:

```
                Recursive function
                         |
                Maximum call depth
                         |
              Memory per active frame
                         |
              Additional data structures
                         |
                  Memoization
                         |
                  Stored output
                         |
                    SPACE
```

### **Your final interview cheat sheet**

Keep this as a reference—not as something to memorize, but as a collection of patterns you can derive.

| Pattern                                     | Typical time            | Typical auxiliary space                                        |
| ------------------------------------------- | ----------------------- | -------------------------------------------------------------- |
| One call: `n → n-1`                         | \\(O(n)\\)              | \\(O(n)\\)                                                     |
| One call with \\(O(n)\\) work at each level | \\(O(n^2)\\)            | \\(O(n)\\)                                                     |
| Two calls: both `n → n-1`                   | \\(O(2^n)\\)            | \\(O(n)\\)                                                     |
| b calls: each `n → n-1`                     | \\(O(b^n)\\)            | \\(O(n)\\)                                                     |
| One call: `n → n/2`                         | \\(O(\log n)\\)         | \\(O(\log n)\\)                                                |
| Two calls: both `n → n/2`                   | \\(O(n)\\)              | \\(O(\log n)\\)                                                |
| Two halves + linear merging                 | \\(O(n\log n)\\)        | \\(O(\log n)\\) stack, often \\(O(n)\\) total auxiliary memory |
| Binary subsets                              | \\(O(2^n)\\)            | \\(O(n)\\), excluding output                                   |
| Subsets with copying                        | \\(O(n2^n)\\)           | \\(O(n2^n)\\) output                                           |
| Permutations without copying                | \\(O(n!)\\)             | \\(O(n)\\)                                                     |
| Permutations with copying                   | \\(O(n \times n!)\\)    | \\(O(n \times n!)\\) output                                    |
| Tree traversal                              | \\(O(n)\\)              | \\(O(h)\\)                                                     |
| Memoized recursion                          | States × work per state | States + recursion stack                                       |

The most important takeaway is:

**Time complexity is about the total amount of work performed. Space complexity is about how much additional memory is simultaneously required.**

And the most important habit is:

**Don't look at a recursive function and guess its complexity. Determine its recursive tree, understand how its subproblems shrink, count the work, and then separately calculate its maximum live memory.**

That reasoning will work across recursion, backtracking, tree algorithms, divide-and-conquer, and recursive dynamic programming.
