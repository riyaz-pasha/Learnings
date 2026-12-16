# **270. Closest Binary Search Tree Value**

**Difficulty:** Easy\
**Topics:** Binary Search Tree, Tree, Binary Search

## **0. Simplifying the problem statement**

You are given:

- The root of a Binary Search Tree (BST).
- A floating-point number `target`.

Your task is to find the integer value in the BST that is **closest to the target**.

Closest means the value with the smallest absolute difference:

\\[ difference = |node.val - target| \\]

Return the value having the minimum difference.

### **Example 1**

```
        4
       / \
      2   5
     / \
    1   3

target = 3.714286

Output = 4
```

Why?

| Node value | Absolute difference |
| ---------- | ------------------- |
| 1          | 2.714286            |
| 2          | 1.714286            |
| 3          | 0.714286            |
| 4          | 0.285714            |
| 5          | 1.285714            |

The closest value is `4`.

### **Example 2**

```
        1

target = 4.428571

Output = 1
```

There is only one node, so that node is necessarily the answer.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Can the BST be empty?**
   - Why: We need to know whether returning a value is always possible.
   - LeetCode guarantees at least one node.
2. **Are duplicate values allowed?**
   - Why: This affects BST ordering and potentially tie handling.
   - The standard problem assumes unique values.
3. **What should happen if two values are equally close?**
   - Why: We need a deterministic tie-breaking rule.
   - LeetCode guarantees that the answer is unique.
4. **Can we modify the tree?**
   - Why: We should know whether modifying node values or pointers is permitted.
   - We don't need to modify the tree.
5. **Are there constraints on tree height?**
   - Why: A highly skewed tree can cause recursive stack overflow.
   - An iterative solution avoids recursion-stack usage.

## **2. Core intuition: Exploit the BST property**

The most important observation is:

**We don't need to visit every node. The BST property tells us which direction to search.**

For every node:

- Values in its left subtree are smaller.
- Values in its right subtree are larger.

Suppose we are currently at a node with value `4`, and:

```
target = 3.2
```

Since `3.2 < 4`, the target is smaller than the current node.

Therefore:

- The current node (`4`) is a potential answer.
- The right subtree contains values even larger than `4`, so it cannot contain a value closer to `3.2` than `4`.
- We should explore the left subtree.

Similarly:

```
target = 4.8
```

Since `4.8 > 4`, we should explore the right subtree.

### **Mental model**

At every node, perform two operations:

1. Update the best answer seen so far.
2. Move toward the target using the BST property.

\#chatgpt-mermaid-\_r_g8t\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_g8t\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_g8t\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_g8t\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_g8t\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_g8t\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_g8t\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_g8t\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_g8t\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_g8t\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g8t\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g8t\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_g8t\_ p{margin:0;}#chatgpt-mermaid-\_r_g8t\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_g8t\_ .label text,#chatgpt-mermaid-\_r_g8t\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ .node rect,#chatgpt-mermaid-\_r_g8t\_ .node circle,#chatgpt-mermaid-\_r_g8t\_ .node ellipse,#chatgpt-mermaid-\_r_g8t\_ .node polygon,#chatgpt-mermaid-\_r_g8t\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .rough-node .label text,#chatgpt-mermaid-\_r_g8t\_ .node .label text,#chatgpt-mermaid-\_r_g8t\_ .image-shape .label,#chatgpt-mermaid-\_r_g8t\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_g8t\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .rough-node .label,#chatgpt-mermaid-\_r_g8t\_ .node .label,#chatgpt-mermaid-\_r_g8t\_ .image-shape .label,#chatgpt-mermaid-\_r_g8t\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_g8t\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_g8t\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g8t\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g8t\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_g8t\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_g8t\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_g8t\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_g8t\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_g8t\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_g8t\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_g8t\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_g8t\_ .icon-shape,#chatgpt-mermaid-\_r_g8t\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_g8t\_ .icon-shape p,#chatgpt-mermaid-\_r_g8t\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_g8t\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_g8t\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_g8t\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_g8t\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_g8t\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_g8t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_g8t\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_g8t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_g8t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g8t\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_g8t\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_g8t\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_g8t\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_g8t\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_g8t\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_g8t\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .node rect,#chatgpt-mermaid-\_r_g8t\_ .node circle,#chatgpt-mermaid-\_r_g8t\_ .node ellipse,#chatgpt-mermaid-\_r_g8t\_ .node polygon,#chatgpt-mermaid-\_r_g8t\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_g8t\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_g8t\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_g8t\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_g8t\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_g8t\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Start at rootCalculate absolute differenceIs this node closer?Update closest valueKeep previous answerCompare target with nodeMove leftMove rightReturn immediatelyNode exists?Return closest valueYesNoTarget smallerTarget largerEqualYesNo

## **3. Step-by-step dry run**

Input:

```
        4
       / \
      2   5
     / \
    1   3

target = 3.714286
```

Initialize:

```
int closest = root.val; // 4
```

| Current node | Difference | Closest | Next move |
| ------------ | ---------- | ------- | --------- |
| 4            | 0.285714   | 4       | Left      |
| 2            | 1.714286   | 4       | Right     |
| 3            | 0.714286   | 4       | Right     |
| null         | —          | 4       | Stop      |

Return `4`.

Notice that we never visit nodes `1` and `5`.

That's the advantage of using the BST property.

## **4. All possible solutions**

We will consider three approaches:

| Approach                   | Time complexity | Auxiliary space |
| -------------------------- | --------------- | --------------- |
| 1. Brute-force DFS         | O(n)            | O(h)            |
| 2. Recursive BST traversal | O(h)            | O(h)            |
| 3. Iterative BST traversal | O(h)            | O(1)            |

Here:

- `n` = number of nodes.
- `h` = height of the BST.
- Balanced BST: `h = O(log n)`.
- Skewed BST: `h = O(n)`.

### **Approach 1: Brute-force DFS**

**Idea:** Visit every node, calculate its absolute difference from the target, and maintain the closest value.

We completely ignore the BST property.

```java
/**
 * LeetCode 270: Closest Binary Search Tree Value
 *
 * APPROACH 1: BRUTE-FORCE DFS
 *
 * IDEA:
 * Visit every node because we do not use the BST ordering property.
 * Calculate the absolute difference between each node and target.
 * Keep the node with the minimum difference.
 *
 * WHY IT WORKS:
 * Since every node is examined, we cannot miss the globally
 * closest value.
 *
 * TIME COMPLEXITY: O(n)
 * - We visit all n nodes exactly once.
 * - Each node requires O(1) comparison and arithmetic.
 *
 * SPACE COMPLEXITY: O(h)
 * - Recursive DFS uses O(h) call-stack space.
 * - Balanced tree: O(log n).
 * - Skewed tree: O(n).
 *
 * DISADVANTAGE:
 * We unnecessarily examine nodes that could be eliminated
 * using the BST property.
 */

class SolutionBruteForce {

    private int closest;
    private double minDifference;

    public int closestValue(TreeNode root, double target) {

        // LeetCode guarantees a non-empty BST.
        closest = root.val;
        minDifference = Double.POSITIVE_INFINITY;

        dfs(root, target);

        return closest;
    }

    private void dfs(TreeNode node, double target) {

        // Base case: nothing to process.
        if (node == null) {
            return;
        }

        // Calculate the distance from the current node to target.
        double difference = Math.abs(node.val - target);

        // Update the answer if:
        // 1. We found a smaller difference.
        // 2. The difference is equal, but this value is smaller.
        if (difference < minDifference ||
            (difference == minDifference && node.val < closest)) {

            minDifference = difference;
            closest = node.val;
        }

        // Explore both subtrees because this approach does not
        // exploit the BST property.
        dfs(node.left, target);
        dfs(node.right, target);
    }
}
```

**Interview takeaway:** This is correct, but it doesn't exploit the most important property of the input: BST ordering.

### **Approach 2: Optimal recursive BST traversal**

**Idea:** At each node, compare its value with the target and explore only the relevant subtree.

```java
/**
 * APPROACH 2: RECURSIVE BST SEARCH
 *
 * IDEA:
 * At each node:
 * 1. Consider the current node as a potential answer.
 * 2. Update the closest value if necessary.
 * 3. Move left if target < node.val.
 * 4. Move right if target > node.val.
 *
 * WHY CAN WE IGNORE THE OTHER SUBTREE?
 *
 * Suppose:
 *          8
 *         / \
 *        4   12
 *
 * target = 6
 *
 * The current node is 8.
 *
 * Every value in the right subtree is greater than 8.
 * Since target is 6, none of those values can be closer
 * than 8 itself.
 *
 * Therefore, we only need to explore the left subtree.
 *
 * This argument applies at every node.
 *
 * TIME COMPLEXITY: O(h)
 * - We visit at most one root-to-leaf path.
 * - Balanced BST: O(log n).
 * - Skewed BST: O(n).
 *
 * SPACE COMPLEXITY: O(h)
 * - Recursive calls consume stack space proportional to height.
 *
 * NOTE:
 * We initialize closest using root.val, so we never need
 * an artificial default answer.
 */

class SolutionRecursive {

    public int closestValue(TreeNode root, double target) {

        // Non-empty tree is guaranteed by the problem.
        return dfs(root, target, root.val);
    }

    private int dfs(
            TreeNode node,
            double target,
            int closest
    ) {

        // No more nodes on the search path.
        if (node == null) {
            return closest;
        }

        // Calculate the current node's distance.
        double currentDifference = Math.abs(node.val - target);

        // Calculate the current best answer's distance.
        double bestDifference = Math.abs(closest - target);

        // Update the answer if the current node is better.
        // The second condition handles ties by choosing
        // the smaller integer value.
        if (currentDifference < bestDifference ||
            (currentDifference == bestDifference &&
             node.val < closest)) {

            closest = node.val;
        }

        // Exact match: no other value can be closer.
        if (node.val == target) {
            return node.val;
        }

        // BST property tells us which subtree could contain
        // a better answer.
        if (target < node.val) {

            return dfs(node.left, target, closest);

        } else {

            return dfs(node.right, target, closest);
        }
    }
}
```

**Why is this better?**

Instead of visiting all `n` nodes, we visit at most `h` nodes.

For a balanced BST containing 10,000 nodes:

\\[ h \approx \log_2(10000) \approx 14 \\]

So we examine approximately 14 nodes instead of 10,000.

However, recursion uses stack space, and a skewed tree can produce deep recursion.

We can eliminate that overhead using iteration.

### **Approach 3: Optimal iterative BST traversal (Recommended)**

This is the solution I would recommend in an interview.

**Mental model:**

Think of this as binary search on a tree.

We maintain one variable called `closest` and keep walking toward the target.

No recursion. No stack. No additional data structures.

```java
/**
 * LeetCode 270: Closest Binary Search Tree Value
 *
 * APPROACH 3: ITERATIVE BST SEARCH
 *
 * RECOMMENDED SOLUTION
 *
 * IDEA:
 * Perform binary-search-style traversal on the BST.
 *
 * Maintain:
 * - closest: best node value found so far.
 * - current: node currently being examined.
 *
 * At each node:
 * 1. Calculate its distance from target.
 * 2. Update closest if the current node is better.
 * 3. If target is smaller, move left.
 * 4. If target is larger, move right.
 * 5. If target equals the current value, return immediately.
 *
 * WHY IS THIS OPTIMAL?
 * We only visit nodes on one root-to-leaf path.
 * We don't need recursion, a stack, or a queue.
 *
 * TIME COMPLEXITY: O(h)
 * - At most one node per tree level is visited.
 * - Balanced BST: O(log n).
 * - Skewed BST: O(n).
 *
 * SPACE COMPLEXITY: O(1)
 * - Only two references/variables are maintained.
 * - No recursion stack or auxiliary data structure.
 *
 * IMPORTANT:
 * The tie-breaking condition chooses the smaller value.
 */

class Solution {

    public int closestValue(TreeNode root, double target) {

        // The problem guarantees that root is not null.
        // Initialize with a real node value rather than an
        // arbitrary integer or infinity.
        int closest = root.val;

        // Start traversal from the root.
        TreeNode current = root;

        // Follow exactly one path through the BST.
        while (current != null) {

            // Calculate the distance between current node
            // and the target.
            double currentDifference =
                    Math.abs(current.val - target);

            // Calculate the distance of our current answer.
            double closestDifference =
                    Math.abs(closest - target);

            // Update if:
            // 1. Current node is strictly closer.
            // 2. Both are equally close, but current value
            //    is smaller.
            if (currentDifference < closestDifference ||
                (currentDifference == closestDifference &&
                 current.val < closest)) {

                closest = current.val;
            }

            // Exact match means we found the best possible answer.
            if (current.val == target) {
                return current.val;
            }

            // BST-based pruning:
            // Smaller target -> only left subtree can improve.
            if (target < current.val) {

                current = current.left;

            } else {

                // Larger target -> only right subtree can improve.
                current = current.right;
            }
        }

        // We reached a null child.
        // Return the best candidate encountered along the path.
        return closest;
    }
}
```

## **5. Edge cases to watch out for**

| Edge case                     | Example                     | Expected behavior      |
| ----------------------------- | --------------------------- | ---------------------- |
| Single-node tree              | `[5]`, target `3.2`         | Return `5`             |
| Exact match                   | `[4,2,5]`, target `2`       | Return `2`             |
| Target smaller than all nodes | `[4,2,5]`, target `-10`     | Return `2`             |
| Target larger than all nodes  | `[4,2,5]`, target `100`     | Return `5`             |
| Target between two nodes      | Values `3, 5`, target `4.2` | Return `5`             |
| Equidistant values            | Values `3, 5`, target `4`   | Return `3`             |
| Left-skewed BST               | `5 → 4 → 3 → 2`             | Correctly follow left  |
| Right-skewed BST              | `2 → 3 → 4 → 5`             | Correctly follow right |

### **Important implementation pitfalls**

**1. Don't use integer subtraction for distance.**

Incorrect:

```
int difference = Math.abs(node.val - target);
```

Correct:

```
double difference = Math.abs(node.val - target);
```

The target is a floating-point number, so the difference must also be floating-point.

**2. Don't traverse both subtrees in the optimal solution.**

That would unnecessarily increase complexity to O(n).

**3. Don't forget tie-breaking.**

When two values are equally close, return the smaller value.

```
currentDifference == closestDifference
        && current.val < closest
```

**4. Don't initialize the answer to zero.**

Although this particular problem guarantees non-negative node values, initializing with `root.val` is cleaner and makes the algorithm more general.

## **6. Interviewer follow-up questions and answers**

### **Q1. Why is the time complexity O(h) instead of O(log n)?**

Because we visit only one root-to-leaf path.

- Balanced BST: height is O(log n).
- Skewed BST: height is O(n).

Therefore, the general complexity is O(h), not always O(log n).

### **Q2. Can we solve this without recursion?**

Yes. The iterative solution above uses O(1) auxiliary space.

This is generally preferable because it avoids stack overflow for highly skewed trees.

### **Q3. Why don't we need to check both children?**

Consider:

```
        10
       /  \
      5    15

target = 7
```

At node `10`, the target is smaller.

Every value in the right subtree is greater than `10`.

Therefore, no right-subtree value can be closer to `7` than `10` itself.

Since we have already considered `10`, we only need to explore the left subtree.

The same reasoning applies symmetrically.

### **Q4. What if two values have exactly the same distance?**

Return the smaller value.

For example:

```
BST values = 3, 5
target = 4

|3 - 4| = 1
|5 - 4| = 1
```

Answer: `3`.

The iterative implementation handles this explicitly.

### **Q5. Can we use inorder traversal?**

Yes.

Inorder traversal visits BST values in sorted order.

For example:

```
        4
       / \
      2   5
     / \
    1   3

Inorder = 1, 2, 3, 4, 5
```

We could examine every value and maintain the closest one.

However:

- Time complexity: O(n).
- Auxiliary space: O(h) for recursive traversal.
- It does not exploit BST pruning.

It is correct, but less efficient.

### **Q6. Can we solve this using predecessor and successor?**

Yes. This is another interesting BST-based approach.

The closest value must be either:

- The largest value smaller than or equal to the target (predecessor).
- The smallest value greater than or equal to the target (successor).

Why?

Suppose the target is `3.7`:

```
Sorted BST values:

1, 2, 3, 4, 5, 6
       ↑  ↑
      3.7
```

Only `3` and `4` can be the closest candidates.

Any value smaller than `3` is farther away than `3`, and any value larger than `4` is farther away than `4`.

We can find these two candidates using BST searches in O(h) time and O(1) auxiliary space.

Then compare their distances.

This is particularly useful when extending the problem to find the closest `k` values.

### **Q7. What if the interviewer asks for the closest K values instead?**

That is a different problem: LeetCode 272, Closest Binary Search Tree Value II.

Possible approaches include:

- Inorder traversal + sliding window: O(n) time.
- Max heap of size k: O(n log k) time.
- Predecessor/successor stacks: O(h + k) time.

The last approach is particularly interesting because it exploits the BST structure.

### **Q8. Can we prove that the algorithm always finds the correct answer?**

Yes, using the BST invariant.

At every visited node:

1. We consider the current node as a candidate.
2. If `target < node.val`, every value in the right subtree is greater than `node.val`, and therefore farther from the target than `node.val`.
3. Thus, the right subtree can safely be discarded.
4. The symmetric argument applies when `target > node.val`.

Consequently, no discarded subtree can contain a better answer than the candidates already considered.

When traversal terminates, `closest` is the globally closest value.

## **7. Final interview summary**

| Aspect           | Answer                  |
| ---------------- | ----------------------- |
| Problem pattern  | Binary Search Tree      |
| Core technique   | BST traversal + pruning |
| Brute-force      | DFS                     |
| Optimal approach | Iterative BST search    |
| Time complexity  | O(h)                    |
| Auxiliary space  | O(1)                    |
| Balanced tree    | O(log n) time           |
| Skewed tree      | O(n) time               |

**What I would say to the interviewer:**

"I'll exploit the BST ordering property instead of traversing the entire tree. At each node, I'll update the closest candidate and move only toward the subtree that could potentially contain a better answer. I'll use an iterative traversal to achieve O(h) time and O(1) auxiliary space. I'll also handle equal distances by selecting the smaller value."

**One important correction to the clarification section:** The current problem statement specifies that if multiple values are equally close, the smaller value must be returned. We should implement that rule rather than assume a unique answer.

Reference: [LeetCode 270 – Closest Binary Search Tree Value: problem and solutions](https://leetcode.doocs.org/en/lc/270/?utm_source=chatgpt.com).
