# **437. Path Sum III**

**Difficulty:** Medium\
**Topics:** Binary Tree, DFS, Backtracking, Prefix Sum, HashMap

## **0. Simplify the problem statement**

We are given:

- A binary tree.
- An integer `targetSum`.

We need to count how many **downward paths** have a sum equal to `targetSum`.

There are three important rules:

1. A path can start at **any node**, not necessarily the root.
2. A path can end at **any node**, not necessarily a leaf.
3. We can only travel **downwards**, from parent to child. We cannot move upwards or switch between branches.

### **Example**

```
             10
           /    \
          5     -3
         / \      \
        3   2      11
       / \   \
      3  -2   1
```

Target = `8`

Valid paths:

```
Path 1: 5 -> 3
        5 + 3 = 8

Path 2: 5 -> 2 -> 1
        5 + 2 + 1 = 8

Path 3: -3 -> 11
        -3 + 11 = 8
```

Answer = `3`.

**Important observation:** We are counting paths, not finding the longest path or shortest path.

## **1. Clarifying questions to ask the interviewer**

| Question                              | Why clarify?                                                                                   |
| ------------------------------------- | ---------------------------------------------------------------------------------------------- |
| Can a path start from any node?       | Determines whether we need to consider every possible starting point.                          |
| Can a path end at any node?           | Confirms that paths need not reach a leaf.                                                     |
| Can node values be negative?          | Negative values mean we cannot stop searching just because the current sum exceeds the target. |
| Can the tree be empty?                | We need to handle `root == null`.                                                              |
| Can multiple paths have the same sum? | We must count every valid path separately.                                                     |

The constraints confirm that negative values are possible and that node values can be as large as \\(10^9\\).

Therefore, we should use `long` for path sums to avoid integer overflow.

# **2. Core intuition: Three approaches**

We can solve this problem in three ways.

| Approach                               | Time complexity | Auxiliary space |
| -------------------------------------- | --------------- | --------------- |
| Brute force: Start DFS from every node | \\(O(N^2)\\)    | \\(O(H)\\)      |
| Optimized DFS with backtracking        | \\(O(N^2)\\)    | \\(O(H)\\)      |
| Prefix Sum + HashMap                   | \\(O(N)\\)      | \\(O(H)\\)      |

Here:

- `N` = number of nodes.
- `H` = height of the tree.

The third approach is optimal.

# **3. Approach 1: Brute Force — Start DFS from every node**

### **Intuition**

Think of every node as a potential starting point.

For each node:

1. Start a DFS from that node.
2. Calculate the downward path sum.
3. Whenever the sum equals `targetSum`, increment the answer.
4. Continue exploring both children.
5. Repeat for every node in the tree.

### **Code**

```java
class Solution {

    public int pathSum(TreeNode root, int targetSum) {

        // Empty tree contains no valid paths.
        if (root == null) {
            return 0;
        }

        // Count paths starting from the current node.
        int count = countPathsStartingFrom(root, targetSum);

        // Every node can independently become a starting point.
        count += pathSum(root.left, targetSum);
        count += pathSum(root.right, targetSum);

        return count;
    }

    private int countPathsStartingFrom(
            TreeNode node,
            long targetSum) {

        // No more nodes to explore.
        if (node == null) {
            return 0;
        }

        // Include the current node in the path.
        targetSum -= node.val;

        // If the remaining sum becomes zero,
        // the current downward path is valid.
        int count = (targetSum == 0) ? 1 : 0;

        // Continue the same path through either child.
        count += countPathsStartingFrom(node.left, targetSum);
        count += countPathsStartingFrom(node.right, targetSum);

        return count;
    }
}
```

### **Complexity analysis**

**Time:&#x20;**\\(O(N^2)\\)**&#x20;worst case**

- We start a DFS from every node.
- In a skewed tree, each successive DFS can visit almost all remaining nodes.
- Total work becomes:

\\[ N+(N-1)+(N-2)+\dots+1 \\]

\\[ = \frac{N(N+1)}{2}=O(N^2) \\]

**Auxiliary Space:&#x20;**\\(O(H)\\)

- Recursive DFS uses stack space proportional to tree height.
- Balanced tree: \\(O(\log N)\\).
- Skewed tree: \\(O(N)\\).

### **Limitation**

We repeatedly calculate overlapping path sums.

For example, a path starting at the root and a path starting at its child both traverse many of the same nodes.

Can we avoid recalculating these sums?

Yes. We can use a single DFS with backtracking.

# **4. Approach 2: Optimized DFS with Backtracking**

### **Intuition**

Instead of starting a separate DFS from every node, maintain the running sum from the root to the current node.

At every node, we want to count how many suffixes of the current root-to-node path equal `targetSum`.

We can achieve this by storing the running path values and checking possible starting positions.

### **Mental model**

Suppose the current root-to-node path is:

```
10 -> 5 -> 3
```

Running sums:

```
10
10 + 5 = 15
10 + 5 + 3 = 18
```

Target = `8`.

We check all possible contiguous suffixes:

```
3             = 3
5 -> 3        = 8  VALID
10 -> 5 -> 3  = 18
```

The path `5 -> 3` is valid.

### **Code**

```java
class Solution {

    private int count = 0;

    public int pathSum(TreeNode root, int targetSum) {

        // Reset instance state to make the method reusable.
        count = 0;

        // Stores the current root-to-node path.
        List<Long> path = new ArrayList<>();

        dfs(root, targetSum, path);

        return count;
    }

    private void dfs(
            TreeNode node,
            long targetSum,
            List<Long> path) {

        if (node == null) {
            return;
        }

        // Add current node to the current root-to-node path.
        path.add((long) node.val);

        // Start from the current node and move backwards
        // through all ancestors.
        long sum = 0;

        for (int i = path.size() - 1; i >= 0; i--) {

            sum += path.get(i);

            // Every suffix with the target sum represents
            // one valid downward path ending at this node.
            if (sum == targetSum) {
                count++;
            }
        }

        // Explore left and right subtrees.
        dfs(node.left, targetSum, path);
        dfs(node.right, targetSum, path);

        // BACKTRACKING:
        // Remove the current node before returning to its parent.
        // This ensures sibling paths remain independent.
        path.remove(path.size() - 1);
    }
}
```

### **Why is backtracking important?**

Consider:

```
       5
      / \
     3   8
```

When DFS visits the left child, the path is:

```
[5, 3]
```

After finishing the left subtree, we remove `3`.

The path becomes:

```
[5]
```

Now we visit the right child:

```
[5, 8]
```

Without backtracking, values from the left subtree could incorrectly influence paths in the right subtree.

### **Complexity analysis**

**Time:&#x20;**\\(O(N \times H)\\)

- Every node is visited exactly once.
- At each node, we traverse the current path backwards.
- The path can contain at most `H` nodes.

Therefore:

\\[ O(N \times H) \\]

Worst case, a skewed tree has \\(H=N\\), giving:

\\[ O(N^2) \\]

**Auxiliary Space:&#x20;**\\(O(H)\\)

- Recursion stack: \\(O(H)\\).
- Current path list: \\(O(H)\\).

### **Limitation**

We still iterate through all ancestors at every node.

Can we answer the suffix-sum question in constant expected time?

This leads to the optimal approach: **Prefix Sum + HashMap**.

# **5. Approach 3: Optimal — Prefix Sum + HashMap**

This is the most important approach for interviews.

### **Step 1: Understand Prefix Sum**

Consider an array:

```
[10, 5, 3, 2]
```

Prefix sums:

```
Index:       0    1    2    3
Value:      10    5    3    2
Prefix:     10   15   18   20
```

Suppose we want the sum of a subarray ending at index `j`.

The sum from index `i + 1` to `j` is:

\\[ prefix[j] - prefix[i] \\]

If the desired sum is `targetSum`:

\\[ prefix[j] - prefix[i] = targetSum \\]

Rearranging:

\\[ prefix[i] = prefix[j] - targetSum \\]

This is the key observation.

### **Step 2: Apply it to a binary tree**

For every node, maintain the prefix sum from the root to that node.

Suppose:

```
       10
      /
     5
    /
   3
```

Running prefix sums:

```
At node 10: 10
At node 5:  15
At node 3:  18
```

Target = `8`.

At node `3`:

```
Current prefix sum = 18

Required previous prefix sum:
18 - 8 = 10
```

We have previously encountered prefix sum `10` at node `10`.

Therefore:

```
10 -> 5 -> 3
```

is not a valid path because its sum is 18.

But the suffix beginning after prefix 10 is:

```
5 -> 3 = 8
```

So we count one valid path.

### **Step 3: Maintain prefix sums in a HashMap**

We maintain:

```
Map<Long, Integer> prefixFrequency;
```

It stores:

```
Prefix Sum -> Number of occurrences
```

For example:

```
{
    0  -> 1,
    10 -> 1,
    15 -> 1,
    18 -> 1
}
```

Why do we initialize:

```
prefixFrequency.put(0L, 1);
```

Because a path starting from the root itself must also be counted.

For example:

```
       5
      /
     3
```

Target = `8`.

At node `3`:

```
Current prefix = 8

Required previous prefix = 8 - 8 = 0
```

The initial zero prefix allows us to count this path.

### **Step 4: DFS algorithm**

At every node:

1. Calculate the current prefix sum.
2. Calculate `currentPrefix - targetSum`.
3. Check how frequently that required prefix has appeared.
4. Add that frequency to the answer.
5. Insert the current prefix into the HashMap.
6. Recursively process left and right children.
7. Remove the current prefix from the HashMap while backtracking.

The last step is extremely important.

**Why remove the prefix?**

A path can only travel downwards.

A prefix from one subtree must not be used to calculate a path in another subtree.

The HashMap must represent only the prefix sums belonging to the current root-to-node traversal.

## **6. Optimal Java 24 solution**

```java
import java.util.HashMap;
import java.util.Map;

class Solution {

    public int pathSum(TreeNode root, int targetSum) {

        /*
         * PREFIX SUM + HASHMAP
         *
         * prefixFrequency stores:
         *
         *     Prefix Sum -> Frequency
         *
         * A prefix sum represents the sum of values from the root
         * to a particular node along the CURRENT DFS path.
         *
         * Why HashMap?
         *
         * We need to quickly find how many previous prefix sums
         * equal (currentPrefix - targetSum).
         *
         * HashMap provides O(1) expected lookup and insertion.
         *
         * Why Long?
         *
         * Node values can be as large as 10^9 and there can be
         * up to 1000 nodes.
         *
         * A path sum can exceed the Integer range.
         * Therefore, all prefix sums must use long.
         */
        Map<Long, Integer> prefixFrequency = new HashMap<>();

        /*
         * IMPORTANT INITIALIZATION:
         *
         * An empty prefix has sum 0 and occurs once.
         *
         * This handles paths that start directly from the root.
         *
         * Example:
         *
         *     5
         *    /
         *   3
         *
         * Target = 8
         *
         * At node 3:
         * currentPrefix = 8
         * requiredPrefix = 8 - 8 = 0
         *
         * The initial {0 -> 1} allows us to count this path.
         */
        prefixFrequency.put(0L, 1);

        return dfs(root, 0L, targetSum, prefixFrequency);
    }

    private int dfs(
            TreeNode node,
            long currentPrefix,
            int targetSum,
            Map<Long, Integer> prefixFrequency) {

        /*
         * BASE CASE:
         *
         * A null node contributes no paths.
         */
        if (node == null) {
            return 0;
        }

        /*
         * STEP 1: Calculate the current prefix sum.
         *
         * This is the sum of all node values from the root
         * to the current node.
         */
        currentPrefix += node.val;

        /*
         * STEP 2: Find the required previous prefix.
         *
         * Mathematical derivation:
         *
         * currentPrefix - previousPrefix = targetSum
         *
         * Therefore:
         *
         * previousPrefix = currentPrefix - targetSum
         *
         * Every occurrence of this required prefix represents
         * one valid downward path ending at the current node.
         */
        long requiredPrefix = currentPrefix - targetSum;

        /*
         * STEP 3: Count valid paths ending at this node.
         *
         * If requiredPrefix occurred multiple times along the
         * current root-to-node path, each occurrence produces
         * a different valid starting position.
         *
         * getOrDefault returns zero if the prefix was never seen.
         */
        int count = prefixFrequency.getOrDefault(requiredPrefix, 0);

        /*
         * STEP 4: Register the current prefix.
         *
         * Future descendants can use this prefix to calculate
         * valid path sums.
         *
         * merge() increments its frequency by one.
         */
        prefixFrequency.merge(currentPrefix, 1, Integer::sum);

        /*
         * STEP 5: Explore both children.
         *
         * The current prefix remains available while processing
         * descendants because their paths include this node.
         */
        count += dfs(
                node.left,
                currentPrefix,
                targetSum,
                prefixFrequency
        );

        count += dfs(
                node.right,
                currentPrefix,
                targetSum,
                prefixFrequency
        );

        /*
         * STEP 6: BACKTRACKING - VERY IMPORTANT!
         *
         * Remove the current prefix before returning to the parent.
         *
         * Why?
         *
         * Consider:
         *
         *          1
         *         / \
         *        2   3
         *
         * The prefix containing node 2 must not be available
         * when exploring node 3.
         *
         * Paths cannot move between sibling subtrees.
         *
         * We decrement the frequency rather than blindly removing
         * the key because the same prefix sum can occur multiple
         * times along the current path.
         */
        prefixFrequency.merge(currentPrefix, -1, Integer::sum);

        /*
         * STEP 7: Return the total number of valid paths
         * found in this node's subtree.
         */
        return count;
    }
}
```

## **7. Dry run of the optimal approach**

Consider Example 1:

```
             10
           /    \
          5     -3
         / \      \
        3   2      11
       / \   \
      3  -2   1
```

Target = `8`.

Initially:

```
HashMap = { 0 : 1 }
Answer  = 0
```

We perform DFS.

| Current node | Prefix sum | Required prefix | Paths found |
| ------------ | ---------- | --------------- | ----------- |
| 10           | 10         | 2               | 0           |
| 5            | 15         | 7               | 0           |
| 3            | 18         | 10              | 1           |
| 3            | 21         | 13              | 0           |
| -2           | 16         | 8               | 0           |
| 2            | 17         | 9               | 0           |
| 1            | 18         | 10              | 1           |
| -3           | 7          | -1              | 0           |
| 11           | 18         | 10              | 1           |

Total:

```
Answer = 3
```

Notice that the prefix sum `10` appears multiple times along different traversal paths.

Backtracking ensures that only prefixes from the current root-to-node path are considered.

# **8. Edge cases to watch out for**

| Edge case                   | Input idea             | Expected behavior   |
| --------------------------- | ---------------------- | ------------------- |
| Empty tree                  | `root = null`          | Return 0            |
| Single node matching target | `[5]`, target = 5      | Return 1            |
| Single node not matching    | `[5]`, target = 3      | Return 0            |
| Negative values             | `[1,-1]`, target = 0   | Return 1            |
| Multiple valid paths        | Example 1              | Return 3            |
| Entire tree is a valid path | `[1,2,3]`, target = 6  | Return 1            |
| Repeated prefix sums        | `[1,-1,1]`, target = 1 | Return 2            |
| Large node values           | Values near \\(10^9\\) | Use `long` for sums |

### **Particularly important: Duplicate prefix sums**

Consider:

```
       1
      /
    -1
      \
       1
```

Target = `1`.

Prefix sums:

```
Node 1:  1
Node -1: 0
Node 1:  1
```

At the bottom node:

```
Current prefix = 1
Required prefix = 1 - 1 = 0
```

The prefix `0` occurred once.

Additionally, the initial prefix `0` represents the path starting at the root.

The algorithm correctly counts both valid paths:

```
1

1 -> -1 -> 1
```

Answer = `2`.

This is why we store frequencies rather than simply a boolean indicating whether a prefix exists.

# **9. Interviewer follow-up questions**

### **Q1. Why can't we simply use a global HashSet instead of a HashMap?**

Because the same prefix sum can appear multiple times along the current path.

Each occurrence can represent a different valid starting position.

We need frequencies, not just existence.

### **Q2. Why do we need backtracking?**

Because paths must be continuous and downward.

A prefix from the left subtree cannot be used when processing the right subtree.

Backtracking ensures the HashMap represents only the current root-to-node path.

### **Q3. Why initialize the HashMap with&#x20;**`{0: 1}`**?**

To account for paths that begin at the root.

Without it, a path whose entire root-to-current-node sum equals the target would not be counted.

### **Q4. Why do we decrement the prefix frequency instead of removing the key directly?**

Because identical prefix sums can occur multiple times on the current path.

For example:

```
       1
      /
     0
    /
   0
```

The prefix sum `1` occurs at all three nodes.

Removing it completely when backtracking from one node would destroy information belonging to its ancestors.

We must decrement its frequency.

### **Q5. Can the answer exceed Integer.MAX_VALUE?**

Under the given constraint of at most 1000 nodes, the maximum possible number of downward paths is achieved in a skewed tree:

\\[ \frac{N(N+1)}{2} \\]

For \\(N=1000\\):

\\[ \frac{1000 \times 1001}{2}=500500 \\]

Therefore, `int` is sufficient for the answer.

However, `long` is necessary for prefix sums.

### **Q6. What is the difference between Prefix Sum + HashMap and the backtracking list approach?**

| Feature         | Backtracking list        | Prefix Sum + HashMap       |
| --------------- | ------------------------ | -------------------------- |
| Stores          | Current path values      | Prefix sum frequencies     |
| Checks          | Every ancestor           | One HashMap lookup         |
| Work per node   | \\(O(H)\\)               | \\(O(1)\\) expected        |
| Worst-case time | \\(O(N^2)\\)             | \\(O(N)\\) expected        |
| Backtracking    | Remove last list element | Decrement prefix frequency |

### **Q7. Can we solve this using BFS?**

Yes, but we would need to maintain the path or prefix-sum state for each node.

This generally requires additional memory and makes state management more complicated.

DFS with backtracking is more natural because we can share one HashMap across the current traversal path.

### **Q8. What happens if all node values are positive?**

We could potentially use pruning in some approaches because a running sum greater than the target cannot become smaller.

However, the given problem allows negative values, so such pruning is invalid in the general solution.

# **10. Final interview takeaway**

Remember this mental model:

**Path Sum III = Count subarrays in every root-to-node path using Prefix Sum.**

The crucial equation is:

\\[ \boxed{previousPrefix = currentPrefix - targetSum} \\]

The algorithm:

```
DFS(node, currentPrefix):

    1. currentPrefix += node.val

    2. answer += frequency[currentPrefix - targetSum]

    3. frequency[currentPrefix]++

    4. DFS(left)

    5. DFS(right)

    6. frequency[currentPrefix]--   // Backtrack
```

**Complexities:**

- Time: \\(O(N)\\) expected, because every node performs a constant number of expected \\(O(1)\\) HashMap operations.
- Auxiliary space: \\(O(H)\\), for the recursion stack and prefix-frequency map.

**My recommendation for interviews:** First explain the brute-force approach to establish correctness. Then explain why repeated ancestor-sum calculations are wasteful. Finally derive the prefix-sum equation and implement the HashMap + DFS + backtracking solution.

That demonstrates not just that you know the optimal solution, but that you understand why it works.
