# **1339. Maximum Product of Splitted Binary Tree**

**Difficulty:** Medium\
**Pattern:** Binary Tree + Postorder DFS + Subtree Sum + Greedy Optimization

## **0. Simplifying the problem statement**

We are given a binary tree. We need to:

1. Remove exactly one edge from the tree.
2. This divides the original tree into two separate trees.
3. Calculate the sum of node values in each resulting tree.
4. Multiply those two sums.
5. Find the maximum possible product.
6. Return the maximum product modulo \\(10^9+7\\).

**Important:** We must maximize the actual product first and apply modulo only at the end.

### **Example**

```
             1
           /   \
          2     3
         / \   /
        4   5 6
```

Total sum:

\\[ S = 1+2+3+4+5+6 = 21 \\]

Consider removing the edge connecting node `1` and node `3`.

```
             1
           /
          2
         / \
        4   5


        3
       /
      6
```

The two subtree sums are:

- First tree = 15
- Second tree = 6

Product:

\\[ 15 \times 6 = 90 \\]

But another split gives:

\\[ 11 \times 10 = 110 \\]

Therefore, the answer is `110`.

## **1. Clarifying questions to ask the interviewer**

| Question                                               | Why clarify?                                                                                                               |
| ------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------- |
| Can node values be negative?                           | Determines whether certain greedy assumptions hold. Here, values are positive.                                             |
| Can the tree contain duplicate values?                 | Determines whether node values can be used as identifiers. Here, values are unique, but we don't need them as identifiers. |
| Must we remove exactly one edge?                       | Confirms that we must consider every non-root node as a possible subtree root.                                             |
| Can the product exceed the integer range?              | Determines whether we need `long`. Yes, we need `long`.                                                                    |
| Should modulo be applied before or after maximization? | Critical because modulo can change the ordering of products. We maximize first.                                            |

Given the constraints, we know:

- Number of nodes: \\(2 \leq n \leq 50,000\\).
- Node values: \\(1 \leq val \leq 10,000\\).
- The tree is binary.

## **2. Core intuition and mental model**

The most important observation:

**Removing an edge above a node separates that node's entire subtree from the rest of the tree.**

Suppose:

- Total tree sum = `S`.
- Sum of the subtree rooted at some node = `subtreeSum`.

If we remove the edge connecting this node to its parent:

```
              Parent
                |
             [REMOVE]
                |
               Node
              /    \
             ...   ...
```

We get two trees:

```
Tree 1: Subtree rooted at Node

Tree 2: Everything remaining
```

Their sums are:

\\[ subtreeSum \\]

and

\\[ S-subtreeSum \\]

Therefore, the product is:

\\[ P = subtreeSum \times (S-subtreeSum) \\]

Our problem becomes:

**Find the subtree sum that maximizes this expression.**

### **Key mathematical observation**

For a fixed total sum \\(S\\):

\\[ P(x)=x(S-x) \\]

This is a quadratic function.

We can rewrite it as:

\\[ P(x)=\frac{S^2}{4}-\left(x-\frac{S}{2}\right)^2 \\]

This tells us that the product is maximized when the two subtree sums are as close as possible.

In other words:

\\[ subtreeSum \approx \frac{S}{2} \\]

We don't need to sort subtree sums or explicitly construct the resulting trees.

We simply calculate every subtree sum and evaluate its corresponding product.

### **Visual mental model**

\#chatgpt-mermaid-\_r_j5c\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_j5c\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_j5c\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_j5c\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_j5c\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_j5c\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_j5c\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_j5c\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_j5c\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_j5c\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_j5c\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_j5c\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_j5c\_ p{margin:0;}#chatgpt-mermaid-\_r_j5c\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_j5c\_ .label text,#chatgpt-mermaid-\_r_j5c\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ .node rect,#chatgpt-mermaid-\_r_j5c\_ .node circle,#chatgpt-mermaid-\_r_j5c\_ .node ellipse,#chatgpt-mermaid-\_r_j5c\_ .node polygon,#chatgpt-mermaid-\_r_j5c\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .rough-node .label text,#chatgpt-mermaid-\_r_j5c\_ .node .label text,#chatgpt-mermaid-\_r_j5c\_ .image-shape .label,#chatgpt-mermaid-\_r_j5c\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_j5c\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .rough-node .label,#chatgpt-mermaid-\_r_j5c\_ .node .label,#chatgpt-mermaid-\_r_j5c\_ .image-shape .label,#chatgpt-mermaid-\_r_j5c\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_j5c\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_j5c\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_j5c\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_j5c\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_j5c\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_j5c\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_j5c\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_j5c\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_j5c\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_j5c\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_j5c\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_j5c\_ .icon-shape,#chatgpt-mermaid-\_r_j5c\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_j5c\_ .icon-shape p,#chatgpt-mermaid-\_r_j5c\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_j5c\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_j5c\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_j5c\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_j5c\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_j5c\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_j5c\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_j5c\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_j5c\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_j5c\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_j5c\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_j5c\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_j5c\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_j5c\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_j5c\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_j5c\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_j5c\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .node rect,#chatgpt-mermaid-\_r_j5c\_ .node circle,#chatgpt-mermaid-\_r_j5c\_ .node ellipse,#chatgpt-mermaid-\_r_j5c\_ .node polygon,#chatgpt-mermaid-\_r_j5c\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_j5c\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_j5c\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_j5c\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_j5c\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_j5c\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Binary TreeCalculate Total SumCalculate Every Subtree SumFor Each Non-root NodeOther Tree Sum = Total -Subtree SumCalculate ProductUpdate Maximum ProductApply Modulo

### **Why postorder DFS?**

To calculate a node's subtree sum, we need:

- Its own value.
- Its left subtree sum.
- Its right subtree sum.

Therefore:

\\[ subtreeSum(node)=node.val+subtreeSum(left)+subtreeSum(right) \\]

We must process children before their parent.

That's exactly what **postorder traversal** does.

## **3. Edge cases to consider**

| Edge case                                      | Expected handling                                                          |
| ---------------------------------------------- | -------------------------------------------------------------------------- |
| Only two nodes                                 | Only one possible edge removal.                                            |
| Completely skewed tree                         | DFS must handle deep recursion carefully.                                  |
| Balanced tree                                  | Evaluate every possible subtree split.                                     |
| Maximum node values                            | Use `long` for sums and products.                                          |
| Maximum product exceeds modulo                 | Apply modulo only after finding the maximum.                               |
| Maximum product occurs near half the total sum | Evaluate all subtree sums rather than assuming an exact half-split exists. |

**Important Java consideration:** A skewed tree can have 50,000 nodes. Recursive DFS may cause `StackOverflowError` in Java. An iterative postorder traversal is safer for the constraints.

# **4. All possible solutions**

## **Approach 1: Brute force — Remove every edge and calculate both sums**

### **Intuition**

For every non-root node:

1. Temporarily consider its parent edge removed.
2. Traverse the resulting subtree and calculate its sum.
3. Calculate the remaining tree's sum.
4. Calculate their product.
5. Update the maximum.

This approach repeatedly calculates subtree sums.

### **Java 24 implementation**

```java
/**
 * BRUTE FORCE APPROACH
 *
 * Time Complexity: O(N^2)
 *
 * Explanation:
 * - There are N - 1 possible edges to remove.
 * - For each edge, we may traverse O(N) nodes to calculate
 *   the two component sums.
 * - Therefore: O(N * N) = O(N^2).
 *
 * Space Complexity: O(H)
 *
 * Explanation:
 * - DFS uses O(H) recursion stack space.
 * - H is the height of the tree.
 *
 * Not suitable for N = 50,000.
 */
class SolutionBruteForce {

    private static final long MOD = 1_000_000_007L;

    public int maxProduct(TreeNode root) {

        // First calculate the total sum of the original tree.
        long totalSum = calculateSum(root);

        long maxProduct = 0;

        // Every non-root node represents a possible edge removal.
        maxProduct = findMaximumProduct(root, totalSum, maxProduct);

        return (int) (maxProduct % MOD);
    }

    private long calculateSum(TreeNode node) {

        if (node == null) {
            return 0;
        }

        return node.val
                + calculateSum(node.left)
                + calculateSum(node.right);
    }

    private long findMaximumProduct(
            TreeNode node,
            long totalSum,
            long maxProduct) {

        if (node == null) {
            return maxProduct;
        }

        // Removing the edge above this node creates a subtree.
        // The root itself cannot be selected because it has no parent edge.
        if (node != rootReference) {

            long subtreeSum = calculateSum(node);

            long remainingSum = totalSum - subtreeSum;

            long product = subtreeSum * remainingSum;

            maxProduct = Math.max(maxProduct, product);
        }

        maxProduct = findMaximumProduct(
                node.left, totalSum, maxProduct);

        maxProduct = findMaximumProduct(
                node.right, totalSum, maxProduct);

        return maxProduct;
    }
}
```

The above illustrates the brute-force idea, but `rootReference` needs to be maintained as a field initialized to `root` for a complete compilable implementation.

The important drawback is repeated subtree traversal.

## **Approach 2: Better — Calculate subtree sums once, then evaluate products**

We can eliminate repeated calculations.

### **Intuition**

Instead of calculating the same subtree sum multiple times:

1. Perform one DFS to calculate the total tree sum.
2. Perform another DFS to calculate each subtree sum.
3. For each non-root node, calculate:

\\[ product=subtreeSum \times (totalSum-subtreeSum) \\]

4\. Maintain the maximum product.

This reduces the time complexity from \\(O(N^2)\\) to \\(O(N)\\).

### **Java 24 implementation**

```java
/**
 * BETTER APPROACH: TWO DFS TRAVERSALS
 *
 * Time Complexity: O(N)
 *
 * Explanation:
 * - First DFS calculates the total tree sum: O(N).
 * - Second DFS visits every node exactly once: O(N).
 * - Each node requires constant-time arithmetic.
 * - Overall: O(N) + O(N) = O(N).
 *
 * Space Complexity: O(H)
 *
 * Explanation:
 * - Both traversals use recursive DFS.
 * - The maximum recursion stack depth is the tree height H.
 *
 * Note:
 * - This implementation is logically optimal in time complexity.
 * - However, recursion can overflow the Java stack for a skewed tree.
 */
class SolutionTwoDFS {

    private static final long MOD = 1_000_000_007L;

    private long totalSum;
    private long maxProduct;

    public int maxProduct(TreeNode root) {

        // Pass 1: Calculate the sum of all nodes.
        totalSum = calculateTotalSum(root);

        maxProduct = 0;

        // Pass 2: Calculate subtree sums and evaluate split products.
        calculateSubtreeSum(root, true);

        // Modulo must be applied AFTER finding the maximum.
        return (int) (maxProduct % MOD);
    }

    private long calculateTotalSum(TreeNode node) {

        if (node == null) {
            return 0;
        }

        return node.val
                + calculateTotalSum(node.left)
                + calculateTotalSum(node.right);
    }

    private long calculateSubtreeSum(TreeNode node, boolean isRoot) {

        if (node == null) {
            return 0;
        }

        // Postorder: calculate children before the current node.
        long leftSum = calculateSubtreeSum(node.left, false);

        long rightSum = calculateSubtreeSum(node.right, false);

        long subtreeSum = node.val + leftSum + rightSum;

        // The root has no parent edge, so it cannot represent a split.
        if (!isRoot) {

            long remainingSum = totalSum - subtreeSum;

            long product = subtreeSum * remainingSum;

            maxProduct = Math.max(maxProduct, product);
        }

        return subtreeSum;
    }
}
```

This approach is efficient, but we can make it safer for Java by avoiding recursion.

## **Approach 3: Optimal — Iterative Postorder DFS**

This is the implementation I would recommend in a Java interview.

### **Intuition**

We need two things:

1. The total sum of the tree.
2. Every node's subtree sum.

We can calculate both using an iterative traversal.

**Step 1: Calculate total sum.**

Traverse the tree and add all node values.

**Step 2: Generate postorder traversal.**

Use a stack to generate a traversal order and store the nodes.

**Step 3: Process nodes in reverse order.**

When processing a node:

- Its children have already been processed.
- Their subtree sums are available.
- Calculate the current subtree sum.
- Evaluate the product if it is not the root.

We use an `IdentityHashMap` to store subtree sums by node identity.

Why identity-based mapping?

Because subtree sums belong to actual tree nodes, not their values. It also avoids relying on `equals()` or `hashCode()` implementations of `TreeNode`.

### **Visual example**

Consider:

```
             1
           /   \
          2     3
         / \   /
        4   5 6
```

Postorder traversal:

```
4, 5, 2, 6, 3, 1
```

Calculate subtree sums:

| Node | Calculation | Subtree sum |
| ---- | ----------- | ----------- |
| 4    | 4           | 4           |
| 5    | 5           | 5           |
| 2    | 2 + 4 + 5   | 11          |
| 6    | 6           | 6           |
| 3    | 3 + 6       | 9           |
| 1    | 1 + 11 + 9  | 21          |

Total sum = 21.

Now evaluate every non-root node:

| Node | Subtree sum | Remaining sum | Product |
| ---- | ----------- | ------------- | ------- |
| 2    | 11          | 10            | 110     |
| 3    | 9           | 12            | 108     |
| 4    | 4           | 17            | 68      |
| 5    | 5           | 16            | 80      |
| 6    | 6           | 15            | 90      |

Maximum product = 110.

### **Java 24 implementation**

```java
import java.util.*;

/**
 * OPTIMAL APPROACH: ITERATIVE POSTORDER DFS
 *
 * Time Complexity: O(N)
 *
 * Explanation:
 *
 * 1. First traversal:
 *    - Visits every node exactly once.
 *    - Calculates the total sum.
 *    - Time: O(N).
 *
 * 2. Second traversal:
 *    - Generates a traversal order using a stack.
 *    - Every node is pushed and popped exactly once.
 *    - Time: O(N).
 *
 * 3. Reverse processing:
 *    - Every node is processed exactly once.
 *    - Each node performs constant-time arithmetic.
 *    - Time: O(N).
 *
 * Total: O(N) + O(N) + O(N) = O(N).
 *
 *
 * Space Complexity: O(N)
 *
 * Explanation:
 *
 * 1. Stack:
 *    - Can contain O(N) nodes in the worst case.
 *
 * 2. Traversal list:
 *    - Stores all N nodes.
 *
 * 3. IdentityHashMap:
 *    - Stores one subtree sum per node.
 *    - Requires O(N) space.
 *
 * Total auxiliary space: O(N).
 *
 *
 * Why this is recommended:
 * - Optimal O(N) time complexity.
 * - Avoids recursion and StackOverflowError.
 * - Uses long for sums and products.
 * - Applies modulo only after maximization.
 */
class Solution {

    private static final long MOD = 1_000_000_007L;

    public int maxProduct(TreeNode root) {

        // --------------------------------------------------
        // STEP 1: Calculate the total sum of the entire tree.
        // --------------------------------------------------

        long totalSum = 0;

        Deque<TreeNode> stack = new ArrayDeque<>();

        stack.push(root);

        while (!stack.isEmpty()) {

            TreeNode node = stack.pop();

            totalSum += node.val;

            if (node.left != null) {
                stack.push(node.left);
            }

            if (node.right != null) {
                stack.push(node.right);
            }
        }

        // --------------------------------------------------
        // STEP 2: Generate an order that can be reversed
        //         to obtain postorder traversal.
        // --------------------------------------------------

        List<TreeNode> order = new ArrayList<>();

        stack.push(root);

        while (!stack.isEmpty()) {

            TreeNode node = stack.pop();

            order.add(node);

            // Push children into the stack.
            if (node.left != null) {
                stack.push(node.left);
            }

            if (node.right != null) {
                stack.push(node.right);
            }
        }

        // --------------------------------------------------
        // STEP 3: Calculate subtree sums in reverse order.
        // --------------------------------------------------

        Map<TreeNode, Long> subtreeSums = new IdentityHashMap<>();

        long maxProduct = 0;

        // Reversing root-first traversal gives children-first
        // processing, which is equivalent to a valid postorder.
        for (int i = order.size() - 1; i >= 0; i--) {

            TreeNode node = order.get(i);

            // Retrieve already calculated child subtree sums.
            long leftSum = subtreeSums.getOrDefault(node.left, 0L);

            long rightSum = subtreeSums.getOrDefault(node.right, 0L);

            // Calculate the current subtree sum.
            long currentSubtreeSum =
                    node.val + leftSum + rightSum;

            subtreeSums.put(node, currentSubtreeSum);

            // The root cannot be selected because it has no parent edge.
            if (node != root) {

                // Sum of the other component after removing
                // the edge connecting this node to its parent.
                long remainingSum = totalSum - currentSubtreeSum;

                // Calculate product using long to avoid overflow.
                long product = currentSubtreeSum * remainingSum;

                // Update the maximum actual product.
                maxProduct = Math.max(maxProduct, product);
            }
        }

        // --------------------------------------------------
        // STEP 4: Apply modulo ONLY after finding the maximum.
        // --------------------------------------------------

        return (int) (maxProduct % MOD);
    }
}
```

## **5. Why do we use&#x20;**`long`**&#x20;instead of&#x20;**`int`**?**

This is an important interview detail.

Maximum number of nodes:

\\[ N=50,000 \\]

Maximum value of each node:

\\[ val=10,000 \\]

Maximum total sum:

\\[ S=50,000 \times 10,000 \\]

\\[ S=500,000,000 \\]

This fits within Java's `int` range.

However, the product can be approximately:

\\[ \frac{S}{2}\times\frac{S}{2} \\]

\\[ =250,000,000\times250,000,000 \\]

\\[ =62,500,000,000,000,000 \\]

This exceeds the maximum `int` value:

\\[ Integer.MAX\\\_VALUE=2,147,483,647 \\]

Therefore:

```
long product = subtreeSum * remainingSum;
```

Both operands are `long`, so multiplication happens using 64-bit arithmetic.

**Never calculate the product using&#x20;**`int`**&#x20;and then assign it to&#x20;**`long`**.** The overflow would already have happened.

## **6. Why must modulo be applied at the end?**

Suppose we have two possible products:

```
Product A = 1,000,000,010
Product B = 1,000,000,008
```

With modulo \\(1,000,000,007\\):

```
A % MOD = 3
B % MOD = 1
```

In this example, the ordering remains the same, but modulo does not generally preserve ordering.

Therefore, this is incorrect:

```
// WRONG
long product = (subtreeSum * remainingSum) % MOD;

maxProduct = Math.max(maxProduct, product);
```

Correct:

```
// CORRECT
long product = subtreeSum * remainingSum;

maxProduct = Math.max(maxProduct, product);

// Apply modulo after evaluating every possible split.
return (int) (maxProduct % MOD);
```

# **7. Interviewer follow-up questions**

### **Q1. Why does postorder traversal work here?**

Because a node's subtree sum depends on the sums of its children.

Postorder guarantees:

```
Left subtree
Right subtree
Current node
```

Thus, both child sums are available before calculating the current node's sum.

### **Q2. Can we solve this with only one DFS?**

Yes.

A single postorder DFS can calculate the total sum and evaluate products if we retain all subtree sums until the total sum is known.

For example:

1. First DFS stores every subtree sum.
2. Once the root's subtree sum is calculated, it gives the total sum.
3. Iterate over the stored subtree sums and calculate products.

However, this still requires storing subtree sums and is conceptually similar to the two-pass approach.

### **Q3. Can we avoid the HashMap?**

Yes.

We can use a recursive postorder DFS that returns each subtree sum and updates the maximum product after calculating the total sum.

That is exactly what Approach 2 does.

Alternatively, with iterative traversal, we can store subtree sums in an array if every node has a guaranteed unique index.

Here, node values are unique and fall between 1 and N, so we could use:

```
long[] subtreeSums = new long[n + 1];
```

However, the `IdentityHashMap` implementation does not depend on node values or assumptions about indexing.

### **Q4. Why don't we consider removing the edge above the root?**

Because the root has no parent.

Removing an edge above the root is impossible. Also, selecting the entire tree would leave the second component empty, which is not a valid split.

### **Q5. Can we optimize further using the mathematical observation that the two sums should be equal?**

The ideal split is:

\\[ subtreeSum=\frac{totalSum}{2} \\]

However, we cannot arbitrarily choose a subtree sum. Only subtree sums corresponding to actual nodes are valid.

We could find the subtree sum closest to half the total, but this still requires examining all nodes.

Therefore, the overall time complexity remains \\(O(N)\\).

### **Q6. Why is the iterative solution preferable in Java?**

A recursive DFS can reach depth 50,000 in a skewed tree.

Java does not guarantee sufficient stack space for this depth, so recursive DFS can throw:

```
StackOverflowError
```

The iterative implementation uses heap memory for its stack and collections instead.

### **Q7. What is the final complexity?**

| Approach            | Time         | Auxiliary Space |
| ------------------- | ------------ | --------------- |
| Brute force         | \\(O(N^2)\\) | \\(O(H)\\)      |
| Two DFS traversals  | \\(O(N)\\)   | \\(O(H)\\)      |
| Iterative postorder | \\(O(N)\\)   | \\(O(N)\\)      |

# **8. Final interview takeaway**

Remember this problem through three observations:

1. **Removing an edge above a node isolates its entire subtree.**
2. **The resulting product is&#x20;**`subtreeSum * (totalSum - subtreeSum)`**.**
3. **Postorder traversal calculates subtree sums efficiently because children are processed before parents.**

The central formula:

\\[ \boxed{P=subtreeSum\times(totalSum-subtreeSum)} \\]

The optimal time complexity:

\\[ \boxed{O(N)} \\]

The recommended Java implementation is the **iterative postorder DFS**, because it achieves linear time while avoiding recursion-depth issues.

This problem is fundamentally a combination of **tree postorder traversal + subtree aggregation + mathematical optimization**.
