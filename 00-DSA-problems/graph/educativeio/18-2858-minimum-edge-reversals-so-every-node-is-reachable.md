# **2858. Minimum Edge Reversals So Every Node Is Reachable**

**Difficulty:** Hard\
**Pattern:** Graph + Tree + DFS + Rerooting DP (Tree DP)\
**Optimal Time Complexity:** \\(O(N)\\)\
**Optimal Space Complexity:** \\(O(N)\\)

The most important concept in this problem is **Rerooting DP**: calculate the answer for one root, then efficiently derive the answers for every other root without running DFS repeatedly.

## **0. Simplify the problem statement**

You are given:

- `n` nodes numbered from `0` to `n - 1`.
- `n - 1` directed edges.
- If we ignore edge directions, the graph forms a tree.

For every node `i`, determine:

**What is the minimum number of edges we must reverse so that node&#x20;**`i`**&#x20;can reach every other node?**

Important observations:

1. The underlying graph is a tree.
2. There is exactly one path between any two nodes.
3. To reach every node starting from `i`, every edge along every path from `i` must point away from `i`.
4. Therefore, every incorrectly oriented edge must be reversed exactly once.

Our goal is to calculate this minimum for every possible starting node.

## **1. Clarifying questions to ask the interviewer**

| Question                                                    | Why clarify?                                                                        |
| ----------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| Is the underlying undirected graph guaranteed to be a tree? | This allows us to use DFS and rerooting without handling cycles.                    |
| Are there exactly `n - 1` edges?                            | Confirms connectivity when combined with the tree guarantee.                        |
| Can we reverse an edge only once?                           | Reversing an edge twice would never help minimize operations.                       |
| Do we need the answer for every node?                       | Determines whether one DFS is sufficient or rerooting is necessary.                 |
| Can nodes be visited in any order?                          | Confirms that we only need eventual reachability, not a particular traversal order. |

The constraints already guarantee that the underlying graph is a tree, so we can proceed with that assumption.

## **2. Core idea: Rerooting DP**

Let's understand the problem visually.

Consider Example 1:

```
n = 4
edges = [[2,0], [2,1], [1,3]]
```

The directed graph is:

```
       2
      / \
     v   v
     0   1
          \
           v
           3
```

### **Step 1: Convert the directed graph into an undirected tree**

We need to traverse the graph in both directions.

However, we must remember the original edge direction.

For every directed edge `u -> v`, store:

- `u -> v` with cost `0`.
  - We are moving in the original direction.
  - No reversal is required.
- `v -> u` with cost `1`.
  - We are moving against the original direction.
  - This edge must be reversed if we want to move from `v` to `u`.

Our adjacency list becomes:

```
2 -> (0, 0), (1, 0)
0 -> (2, 1)
1 -> (2, 1), (3, 0)
3 -> (1, 1)
```

The second value represents the reversal cost.

### **Step 2: Calculate the answer for node 0**

Let's choose node `0` as our initial root.

To reach every other node from `0`, we need the following directions:

```
0 -> 2 -> 1 -> 3
```

Original directions:

```
2 -> 0
2 -> 1
1 -> 3
```

We need to reverse:

```
2 -> 0
```

Only one reversal is needed.

Therefore:

```
answer[0] = 1
```

### **Step 3: Calculate the answer for the initial root using DFS**

Instead of manually checking every edge, perform DFS from node `0`.

Whenever DFS traverses an edge with cost `1`, increment the reversal count.

Why?

Because that edge currently points toward the current node rather than away from the root.

For node `0`:

```
0 -> 2    cost = 1
2 -> 1    cost = 0
1 -> 3    cost = 0
```

Total:

```
answer[0] = 1
```

### **Step 4: The interesting part — Rerooting**

Now suppose we want the answer for node `2`.

We already know:

```
answer[0] = 1
```

Can we calculate `answer[2]` without running another DFS?

Yes!

Consider the edge connecting `0` and `2`.

Original direction:

```
2 -> 0
```

When the root is `0`, we need to reverse this edge.

When the root changes from `0` to `2`, we no longer need to reverse it.

Therefore:

```
answer[2] = answer[0] - 1
           = 1 - 1
           = 0
```

Now consider moving the root from `2` to `1`.

Original direction:

```
2 -> 1
```

This edge already points away from `2`.

But when the root becomes `1`, the edge must point from `1` to `2`.

Therefore, we need one additional reversal.

```
answer[1] = answer[2] + 1
           = 0 + 1
           = 1
```

Finally, move the root from `1` to `3`.

Original direction:

```
1 -> 3
```

When the root changes from `1` to `3`, we must reverse this edge.

```
answer[3] = answer[1] + 1
           = 1 + 1
           = 2
```

Final answer:

```
[1, 1, 0, 2]
```

### **The most important observation**

When moving the root across one edge:

| Original edge direction | Effect on answer |
| ----------------------- | ---------------- |
| Parent → Child          | Add 1            |
| Child → Parent          | Subtract 1       |

Why?

- If the original edge points from parent to child, it was already correct for the old root. For the new root, it becomes incorrect.
- If the original edge points from child to parent, it was incorrect for the old root. For the new root, it becomes correct.

This gives us the rerooting formula:

\\[ \boxed{ans[child] = ans[parent] + 1 - 2 \times cost} \\]

Where:

- `cost = 0` if the original edge points from parent to child.
- `cost = 1` if the original edge points from child to parent.

Equivalent:

```java
if (cost == 0) {
    answer[child] = answer[parent] + 1;
} else {
    answer[child] = answer[parent] - 1;
}
```

## **3. Visualizing the algorithm**

\#chatgpt-mermaid-\_r_at5\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_at5\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_at5\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_at5\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_at5\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_at5\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_at5\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_at5\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_at5\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_at5\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_at5\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_at5\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_at5\_ p{margin:0;}#chatgpt-mermaid-\_r_at5\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_at5\_ .label text,#chatgpt-mermaid-\_r_at5\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ .node rect,#chatgpt-mermaid-\_r_at5\_ .node circle,#chatgpt-mermaid-\_r_at5\_ .node ellipse,#chatgpt-mermaid-\_r_at5\_ .node polygon,#chatgpt-mermaid-\_r_at5\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .rough-node .label text,#chatgpt-mermaid-\_r_at5\_ .node .label text,#chatgpt-mermaid-\_r_at5\_ .image-shape .label,#chatgpt-mermaid-\_r_at5\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_at5\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .rough-node .label,#chatgpt-mermaid-\_r_at5\_ .node .label,#chatgpt-mermaid-\_r_at5\_ .image-shape .label,#chatgpt-mermaid-\_r_at5\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_at5\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_at5\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_at5\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_at5\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_at5\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_at5\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_at5\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_at5\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_at5\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_at5\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_at5\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_at5\_ .icon-shape,#chatgpt-mermaid-\_r_at5\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_at5\_ .icon-shape p,#chatgpt-mermaid-\_r_at5\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_at5\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_at5\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_at5\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_at5\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_at5\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_at5\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_at5\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_at5\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_at5\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_at5\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_at5\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_at5\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_at5\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_at5\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_at5\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_at5\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .node rect,#chatgpt-mermaid-\_r_at5\_ .node circle,#chatgpt-mermaid-\_r_at5\_ .node ellipse,#chatgpt-mermaid-\_r_at5\_ .node polygon,#chatgpt-mermaid-\_r_at5\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_at5\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_at5\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_at5\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_at5\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_at5\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Build weighted undirectedadjacency listDFS from node 0Calculate answer[0]Traverse tree againApply rerooting formulaCalculate answers for allchildrenReturn answer array

We perform two DFS traversals:

1. First DFS: Calculate the answer for root `0`.
2. Second DFS: Reroot the tree and calculate answers for every other node.

## **4. All possible solutions in Java 24**

### **Approach 1: Brute Force — Run DFS independently for every node**

**Idea:** Treat each node as a root and calculate the number of incorrectly oriented edges using DFS.

```java
import java.util.*;

class Solution {

    // Each adjacency entry represents a neighboring node and reversal cost.
    record Edge(int node, int cost) {}

    public int[] minEdgeReversals(int n, int[][] edges) {

        List<List<Edge>> graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int[] edge : edges) {

            int u = edge[0];
            int v = edge[1];

            // Original direction u -> v:
            // Traversing u -> v requires zero reversals.
            graph.get(u).add(new Edge(v, 0));

            // Traversing v -> u requires reversing the original edge.
            graph.get(v).add(new Edge(u, 1));
        }

        int[] answer = new int[n];

        // Try every node as the starting root.
        for (int root = 0; root < n; root++) {

            answer[root] = dfs(root, -1, graph);
        }

        return answer;
    }

    private int dfs(
            int node,
            int parent,
            List<List<Edge>> graph) {

        int reversals = 0;

        for (Edge edge : graph.get(node)) {

            int next = edge.node();

            // Avoid visiting the parent again.
            if (next == parent) {
                continue;
            }

            // Count the reversal required for this edge,
            // then recursively process the remaining subtree.
            reversals += edge.cost();

            reversals += dfs(next, node, graph);
        }

        return reversals;
    }
}
```

**Complexity analysis:**

- Building adjacency list: \\(O(N)\\).
- One DFS: \\(O(N)\\), because every node and edge is visited once.
- Running DFS for all `N` roots: \\(O(N^2)\\).
- Adjacency list: \\(O(N)\\).
- Recursion stack: \\(O(N)\\) in the worst case.

Total:

- **Time:** \\(O(N^2)\\).
- **Space:** \\(O(N)\\).

Why is this inefficient?

We repeatedly calculate reversal costs for the same edges. Most of the work is redundant.

We need a way to reuse the answer from the previous root.

### **Approach 2: Optimal — Two DFS + Rerooting DP**

This is the optimal solution.

The key is that we calculate the answer for node `0` once and derive every other answer from it.

```java
import java.util.*;

class Solution {

    // Represents a neighboring node and the cost of traversing
    // from the current node to that neighbor.
    record Edge(int node, int cost) {}

    private List<List<Edge>> graph;

    public int[] minEdgeReversals(int n, int[][] edges) {

        graph = new ArrayList<>();

        // Initialize adjacency list.
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        // ---------------------------------------------------------
        // STEP 1: Build a weighted undirected adjacency list.
        // ---------------------------------------------------------

        for (int[] edge : edges) {

            int u = edge[0];
            int v = edge[1];

            // Original edge: u -> v.
            // Traversing u -> v requires no reversal.
            graph.get(u).add(new Edge(v, 0));

            // Reverse traversal: v -> u.
            // The original edge must be reversed to allow this.
            graph.get(v).add(new Edge(u, 1));
        }

        int[] answer = new int[n];

        // ---------------------------------------------------------
        // STEP 2: Calculate the answer for root 0.
        // ---------------------------------------------------------

        // Assume node 0 is our initial root.
        // Every edge pointing toward the root must be reversed.
        answer[0] = calculateInitialCost(0, -1);

        // ---------------------------------------------------------
        // STEP 3: Reroot the tree to calculate all other answers.
        // ---------------------------------------------------------

        calculateAllAnswers(0, -1, answer);

        return answer;
    }

    private int calculateInitialCost(int node, int parent) {

        int reversals = 0;

        for (Edge edge : graph.get(node)) {

            int next = edge.node();

            // Since the underlying graph is a tree,
            // skipping the parent is sufficient to avoid revisiting nodes.
            if (next == parent) {
                continue;
            }

            // cost = 1 means the original edge points toward
            // the current root, so it must be reversed.
            reversals += edge.cost();

            // Process the remaining subtree.
            reversals += calculateInitialCost(next, node);
        }

        return reversals;
    }

    private void calculateAllAnswers(
            int node,
            int parent,
            int[] answer) {

        for (Edge edge : graph.get(node)) {

            int next = edge.node();
            int cost = edge.cost();

            if (next == parent) {
                continue;
            }

            // -----------------------------------------------------
            // REROOTING FORMULA
            // -----------------------------------------------------
            //
            // We are moving the root from 'node' to 'next'.
            //
            // Case 1: cost == 0
            // Original direction: node -> next.
            //
            // This edge was correct for the old root.
            // It becomes incorrect for the new root.
            // Therefore, add 1 reversal.
            //
            // Case 2: cost == 1
            // Original direction: next -> node.
            //
            // This edge was incorrect for the old root.
            // It becomes correct for the new root.
            // Therefore, remove 1 reversal.
            //
            // General formula:
            //
            // answer[next] = answer[node] + 1 - 2 * cost
            //
            // -----------------------------------------------------

            answer[next] = answer[node] + 1 - 2 * cost;

            // Continue rerooting into the child's subtree.
            calculateAllAnswers(next, node, answer);
        }
    }
}
```

### **Complexity analysis**

Let:

- `N` = number of nodes.
- `E` = number of edges.

Since the graph is a tree:

\\[ E = N - 1 \\]

**Time complexity:**

1. Building adjacency list: \\(O(N)\\).
2. First DFS:
   - Every node is visited once.
   - Every edge is processed twice in the undirected adjacency list.
   - Complexity: \\(O(N)\\).
3. Second DFS:
   - Every node is visited once.
   - Every edge is processed twice.
   - Each answer is calculated in constant time.
   - Complexity: \\(O(N)\\).

Therefore:

\\[ O(N) + O(N) + O(N) = \boxed{O(N)} \\]

**Space complexity:**

1. Adjacency list: \\(O(N)\\).
2. Answer array: \\(O(N)\\).
3. First DFS recursion stack: \\(O(N)\\) worst case.
4. Second DFS recursion stack: \\(O(N)\\) worst case.

Therefore:

\\[ \boxed{O(N)} \\]

**Why is this optimal?**

We must produce `N` answers, so merely writing the output requires \\(O(N)\\) time.

Our algorithm achieves \\(O(N)\\), which is asymptotically optimal.

## **5. Edge cases to watch out for**

| Edge case                              | Example                          | Expected output |
| -------------------------------------- | -------------------------------- | --------------- |
| Already correctly oriented from node 0 | `n=3, edges=[[0,1],[1,2]]`       | `[0,1,2]`       |
| Completely reversed chain              | `n=3, edges=[[2,1],[1,0]]`       | `[2,1,0]`       |
| Star-shaped tree                       | `n=4, edges=[[0,1],[2,0],[0,3]]` | `[1,2,1,2]`     |
| Minimum number of nodes                | `n=2, edges=[[1,0]]`             | `[1,0]`         |
| Arbitrary node numbering               | `n=3, edges=[[1,2],[2,0]]`       | `[2,0,1]`       |

### **Important implementation considerations**

**1. Do not confuse traversal direction with original direction.**

The `cost` is relative to the current adjacency traversal.

**2. Do not run DFS without tracking the parent.**

The graph is represented as undirected, so we must avoid traversing back to the parent.

**3. Be careful with the rerooting formula.**

Remember:

```java
answer[child] = answer[parent] + 1 - 2 * cost;
```

Not:

```java
answer[child] = answer[parent] + cost;
```

**4. Recursion depth in Java**

The constraints allow up to \\(10^5\\) nodes.

A tree can be a straight chain of \\(10^5\\) nodes. Recursive DFS can cause `StackOverflowError` in Java.

For production-quality Java code, an iterative DFS is safer.

## **6. Production-ready Java 24 solution — Iterative DFS**

This version avoids recursion completely.

We use:

- An iterative traversal to calculate the initial answer.
- An iterative traversal to propagate answers through rerooting.

```java
import java.util.*;

class Solution {

    record Edge(int node, int cost) {}

    public int[] minEdgeReversals(int n, int[][] edges) {

        List<List<Edge>> graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        // Build the weighted undirected adjacency list.
        for (int[] edge : edges) {

            int u = edge[0];
            int v = edge[1];

            // Original direction u -> v.
            graph.get(u).add(new Edge(v, 0));

            // Reverse direction v -> u.
            graph.get(v).add(new Edge(u, 1));
        }

        int[] answer = new int[n];

        // Parent information prevents revisiting nodes.
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        // Store the cost of the edge connecting each node to its parent.
        int[] parentCost = new int[n];

        // ---------------------------------------------------------
        // STEP 1: Iterative DFS to calculate answer[0].
        // ---------------------------------------------------------

        Deque<Integer> stack = new ArrayDeque<>();

        stack.push(0);
        parent[0] = 0;

        int initialCost = 0;

        while (!stack.isEmpty()) {

            int node = stack.pop();

            for (Edge edge : graph.get(node)) {

                int next = edge.node();

                if (next == parent[node]) {
                    continue;
                }

                parent[next] = node;
                parentCost[next] = edge.cost();

                // Every edge with cost 1 must be reversed
                // to make all nodes reachable from root 0.
                initialCost += edge.cost();

                stack.push(next);
            }
        }

        answer[0] = initialCost;

        // ---------------------------------------------------------
        // STEP 2: Iterative rerooting DFS.
        // ---------------------------------------------------------

        stack.push(0);

        while (!stack.isEmpty()) {

            int node = stack.pop();

            for (Edge edge : graph.get(node)) {

                int next = edge.node();

                if (next == parent[node]) {
                    continue;
                }

                // Moving the root from node to next:
                //
                // cost = 0 -> add one reversal.
                // cost = 1 -> remove one reversal.
                //
                // This reuses the answer already calculated
                // for the parent node.
                answer[next] = answer[node]
                        + 1
                        - 2 * edge.cost();

                stack.push(next);
            }
        }

        return answer;
    }
}
```

### **Complexity**

| Operation            | Time       | Space      |
| -------------------- | ---------- | ---------- |
| Build adjacency list | \\(O(N)\\) | \\(O(N)\\) |
| First iterative DFS  | \\(O(N)\\) | \\(O(N)\\) |
| Second iterative DFS | \\(O(N)\\) | \\(O(N)\\) |
| Total                | \\(O(N)\\) | \\(O(N)\\) |

This is the implementation I would recommend submitting in Java when handling the maximum constraints.

## **7. Interviewer follow-up questions**

### **Q1. Why do we need two DFS traversals?**

The first DFS calculates the answer for one fixed root.

The second DFS uses rerooting DP to calculate the answers for all other roots using the already calculated answer.

This avoids repeating the same work for every node.

### **Q2. Why does the rerooting formula add or subtract exactly one?**

When changing the root across an edge, only that edge changes its relationship to the root.

All other edges maintain their contribution to the reversal count.

Therefore, the answer can change only by `+1` or `-1`.

### **Q3. Why is a weighted undirected graph necessary?**

The original graph is directed, but we need to traverse it in both directions.

The weights preserve the original orientation information:

- `0`: Traversing in the original direction.
- `1`: Traversing against the original direction.

Without these weights, we would lose the information needed to calculate reversals.

### **Q4. Can we solve this using BFS instead of DFS?**

Yes.

DFS and BFS both traverse the entire tree.

We can use a queue instead of a stack in both passes. The rerooting formula remains exactly the same.

### **Q5. Why does every edge need to point away from the chosen root?**

In a tree, there is exactly one path between any two nodes.

For the root to reach every node, it must be able to follow the unique path to each node.

Consequently, every edge must point away from the root.

### **Q6. Can the answer be negative?**

No.

The initial answer is non-negative, and rerooting only changes it by the contribution of one edge.

The resulting answer represents a minimum number of reversals, so it is always between `0` and `N - 1`.

### **Q7. Can this approach work on a general directed graph?**

Not directly.

The uniqueness of paths in a tree is essential to this solution.

In a graph containing cycles, multiple paths may exist, and reversing one edge can interact with alternative paths. The problem requires a different approach.

## **8. Final interview revision**

Remember these three things:

**1. Convert the directed tree into a weighted undirected tree.**

```java
graph.get(u).add(new Edge(v, 0));
graph.get(v).add(new Edge(u, 1));
```

**2. Calculate the answer for one initial root.**

```java
answer[0] = initialCost;
```

**3. Reroot using the most important formula.**

```java
answer[child] = answer[parent] + 1 - 2 * cost;
```

### **Complexity comparison**

| Approach                         | Time         | Space      |
| -------------------------------- | ------------ | ---------- |
| Brute force: DFS from every node | \\(O(N^2)\\) | \\(O(N)\\) |
| Two DFS + Rerooting DP           | \\(O(N)\\)   | \\(O(N)\\) |
| Two iterative DFS + Rerooting DP | \\(O(N)\\)   | \\(O(N)\\) |

**The key interview takeaway:** Whenever a tree problem asks you to calculate an answer for every possible root, think about **Rerooting DP**. Instead of solving the entire problem independently for every root, calculate one answer and derive the remaining answers by examining how the answer changes when moving the root across an edge.

