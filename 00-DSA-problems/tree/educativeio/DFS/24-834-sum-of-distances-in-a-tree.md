# **834. Sum of Distances in Tree**

**Difficulty:** Hard\
**Pattern:** Tree DP + DFS + Rerooting Technique (Postorder + Preorder)

The optimal solution uses **two DFS traversals** to calculate the sum of distances from every node to all other nodes in **O(n) time**.

## **0. Simplify the problem**

We are given:

- `n` nodes labeled from `0` to `n - 1`.
- An undirected tree containing exactly `n - 1` edges.
- We need to calculate the sum of distances from every node to every other node.

For every node `i`:

\\[ answer[i] = \sum\_{j=0}^{n-1} distance(i,j) \\]

Remember:

- Distance means the number of edges between two nodes.
- Since this is a tree, there is exactly one path between any two nodes.

### **Example**

```
          0
         / \
        1   2
           /|\
          3 4 5
```

For node `0`:

| Destination | Distance |
| ----------- | -------- |
| 1           | 1        |
| 2           | 1        |
| 3           | 2        |
| 4           | 2        |
| 5           | 2        |

Therefore:

\\[ answer[0] = 1+1+2+2+2 = 8 \\]

Final answer:

```
[8, 12, 6, 10, 10, 10]
```

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Is the graph guaranteed to be a tree?**
   - Important because a tree is connected and has exactly one path between any two nodes.
   - We can avoid handling cycles and disconnected components.
2. **Can node values or distances exceed the integer range?**
   - The maximum distance sum is approximately \\(O(n^2)\\).
   - We should use `int` or `long` based on constraints. Here, with \\(n \leq 30000\\), the answer fits in Java `int`.
3. **Can we use recursion?**
   - Important because a highly skewed tree can have depth \\(O(n)\\).
   - Java may encounter `StackOverflowError`, so iterative DFS is safer.
4. **Are the edges undirected?**
   - Yes. We need to construct an undirected adjacency list.

# **2. Core intuition: Rerooting DP**

This is the most important part of the problem.

The key observation:

**Instead of independently calculating the distance sum for every node, calculate the answer for one root and derive the answers of its neighbors.**

This technique is called **Tree Rerooting DP**.

We divide the solution into two DFS traversals.

### **Phase 1: Calculate subtree information**

Initially, consider node `0` as the root.

For every node, calculate:

- `count[node]`: Number of nodes in its subtree, including itself.
- `answer[0]`: Sum of distances from node `0` to all other nodes.

For the example:

```
          0
         / \
        1   2
           /|\
          3 4 5
```

Subtree sizes:

```
count[0] = 6
count[1] = 1
count[2] = 4
count[3] = 1
count[4] = 1
count[5] = 1
```

Calculate the initial answer:

\\[ answer[0] = 1+1+2+2+2 = 8 \\]

We can calculate this using a postorder traversal.

### **Phase 2: Reroot the tree**

Now comes the interesting part.

Suppose we know:

\\[ answer[parent] = \text{sum of distances from parent to all nodes} \\]

We want to calculate:

\\[ answer[child] = \text{sum of distances from child to all nodes} \\]

Imagine moving the root from `parent` to `child`.

What happens to distances?

```
              parent
             /      \
          child     Other nodes
```

When moving from parent to child:

**Group 1: Nodes inside child's subtree**

Every node in this subtree becomes one edge closer.

Therefore, the total distance decreases by:

\\[ count[child] \\]

**Group 2: Nodes outside child's subtree**

Every node outside this subtree becomes one edge farther away.

There are:

\\[ n-count[child] \\]

such nodes.

Therefore, the total distance increases by:

\\[ n-count[child] \\]

Combining both:

\\[ answer[child] = answer[parent] -count[child] +(n-count[child]) \\]

Simplifying:

\\[ \boxed{ answer[child] = answer[parent] + n - 2 \times count[child] } \\]

This is the entire trick!

### **Visual understanding**

Suppose we move the root across an edge:

```
Before:

       P
      /|\
     C A B

After:

       C
      / \
     P   Subtree of C
```

More generally:

- All nodes on the child's side get closer by 1.
- All nodes on the parent's side get farther by 1.

We don't need to recalculate every distance. We just need the subtree size.

### **Mermaid diagram**

\#chatgpt-mermaid-\_r_hon\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_hon\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_hon\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_hon\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_hon\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_hon\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_hon\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_hon\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_hon\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_hon\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hon\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hon\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_hon\_ p{margin:0;}#chatgpt-mermaid-\_r_hon\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_hon\_ .label text,#chatgpt-mermaid-\_r_hon\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ .node rect,#chatgpt-mermaid-\_r_hon\_ .node circle,#chatgpt-mermaid-\_r_hon\_ .node ellipse,#chatgpt-mermaid-\_r_hon\_ .node polygon,#chatgpt-mermaid-\_r_hon\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .rough-node .label text,#chatgpt-mermaid-\_r_hon\_ .node .label text,#chatgpt-mermaid-\_r_hon\_ .image-shape .label,#chatgpt-mermaid-\_r_hon\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_hon\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .rough-node .label,#chatgpt-mermaid-\_r_hon\_ .node .label,#chatgpt-mermaid-\_r_hon\_ .image-shape .label,#chatgpt-mermaid-\_r_hon\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_hon\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_hon\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hon\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hon\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_hon\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_hon\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_hon\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_hon\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_hon\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_hon\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_hon\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_hon\_ .icon-shape,#chatgpt-mermaid-\_r_hon\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_hon\_ .icon-shape p,#chatgpt-mermaid-\_r_hon\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_hon\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_hon\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_hon\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_hon\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_hon\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_hon\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_hon\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_hon\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_hon\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hon\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_hon\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_hon\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_hon\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_hon\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_hon\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_hon\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .node rect,#chatgpt-mermaid-\_r_hon\_ .node circle,#chatgpt-mermaid-\_r_hon\_ .node ellipse,#chatgpt-mermaid-\_r_hon\_ .node polygon,#chatgpt-mermaid-\_r_hon\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_hon\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_hon\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_hon\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_hon\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_hon\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Build adjacency listRoot tree at node 0First DFS: calculate subtreesizesCalculate answer[0]Second DFS: reroot DPanswer[child] =answer[parent] + n - 2 \*count[child]Return answer

# **3. Edge cases**

| Edge case                  | Expected behavior                          |
| -------------------------- | ------------------------------------------ |
| Single node                | Answer is `[0]`                            |
| Two nodes                  | Answer is `[1, 1]`                         |
| Straight-line tree         | Handles maximum depth                      |
| Star-shaped tree           | Handles many children                      |
| Root has multiple subtrees | Correctly calculates subtree sizes         |
| Large tree                 | Must avoid unnecessary repeated traversals |

# **4. All possible solutions**

## **Approach 1: Brute Force — BFS from every node**

### **Intuition**

For every node:

1. Run BFS starting from that node.
2. Calculate its distance to every other node.
3. Add all distances.
4. Store the result.

This is straightforward but inefficient.

### **Java 24 implementation**

```java

import java.util.*;

class SolutionBruteForce {

    public int[] sumOfDistancesInTree(int n, int[][] edges) {

        // Build an undirected adjacency list.
        List<List<Integer>> graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];

            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        int[] answer = new int[n];

        // Run BFS independently from every node.
        for (int start = 0; start < n; start++) {

            boolean[] visited = new boolean[n];

            // Each queue entry contains (node, distance).
            record State(int node, int distance) {}

            Queue<State> queue = new ArrayDeque<>();

            queue.offer(new State(start, 0));
            visited[start] = true;

            int distanceSum = 0;

            while (!queue.isEmpty()) {

                State current = queue.poll();

                int node = current.node();
                int distance = current.distance();

                distanceSum += distance;

                for (int neighbor : graph.get(node)) {

                    if (!visited[neighbor]) {

                        visited[neighbor] = true;

                        queue.offer(
                            new State(neighbor, distance + 1)
                        );
                    }
                }
            }

            answer[start] = distanceSum;
        }

        return answer;

        /*
         * TIME COMPLEXITY:
         *
         * Building adjacency list: O(n).
         *
         * One BFS visits every node and edge:
         * O(V + E) = O(n), because E = n - 1.
         *
         * We execute BFS n times.
         *
         * Total: O(n * n) = O(n²).
         *
         * SPACE COMPLEXITY:
         *
         * Adjacency list: O(n).
         * Visited array: O(n).
         * BFS queue: O(n).
         *
         * Total: O(n).
         *
         * WHY NOT OPTIMAL?
         *
         * We repeatedly calculate distances that overlap
         * heavily between different starting nodes.
         *
         * We need a way to reuse previous calculations.
         */
    }
}

```

## **Approach 2: Tree DP — Two DFS traversals (Optimal)**

This is the expected interview solution.

We use two traversals:

**First DFS: Postorder**

Calculate:

1. Subtree size of every node.
2. Initial distance sum from root `0`.

**Second DFS: Preorder**

Use the rerooting formula to calculate every other answer.

### **First DFS: Postorder**

For every node:

\\[ count[node] = 1 + \sum count[child] \\]

Why?

A subtree contains:

- The current node itself.
- All nodes belonging to its children's subtrees.

To calculate the initial distance sum:

\\[ answer[0] = \sum distance(0,i) \\]

For every child:

\\[ answer[parent] += answer[child] + count[child] \\]

Why?

Every node in the child's subtree is one edge farther from the parent than from the child.

Therefore, the sum of distances contributed by that subtree is:

\\[ answer[child] + count[child] \\]

We only need to accumulate contributions from the root's children to calculate `answer[0]`.

### **Second DFS: Preorder**

For each parent-child edge:

\\[ \boxed{answer[child] = answer[parent] + n - 2 \times count[child]} \\]

We calculate the parent answer before processing its children.

Therefore, preorder traversal is ideal.

### **Complete Java 24 implementation (Iterative — Recommended)**

This implementation avoids recursion depth issues.

```java

import java.util.*;

class Solution {

    public int[] sumOfDistancesInTree(int n, int[][] edges) {

        // --------------------------------------------------
        // STEP 1: BUILD ADJACENCY LIST
        // --------------------------------------------------

        List<List<Integer>> graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int[] edge : edges) {

            int u = edge[0];
            int v = edge[1];

            // Tree is undirected.
            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        // --------------------------------------------------
        // STEP 2: INITIALIZE ARRAYS
        // --------------------------------------------------

        // count[u] = number of nodes in subtree rooted at u.
        int[] count = new int[n];

        // answer[u] = sum of distances from u to all nodes.
        int[] answer = new int[n];

        // Parent array helps us distinguish children
        // from the parent in the undirected adjacency list.
        int[] parent = new int[n];

        Arrays.fill(parent, -1);

        // Store nodes in traversal order.
        // We will process them in reverse for postorder DP.
        int[] order = new int[n];

        int index = 0;

        // --------------------------------------------------
        // STEP 3: BUILD ROOTED TREE USING ITERATIVE DFS
        // --------------------------------------------------

        // Initially, root the tree at node 0.
        Deque<Integer> stack = new ArrayDeque<>();

        stack.push(0);

        parent[0] = -2;

        while (!stack.isEmpty()) {

            int node = stack.pop();

            order[index++] = node;

            for (int neighbor : graph.get(node)) {

                // Do not revisit the parent.
                if (neighbor == parent[node]) {
                    continue;
                }

                parent[neighbor] = node;

                stack.push(neighbor);
            }
        }

        // --------------------------------------------------
        // STEP 4: FIRST DP - POSTORDER
        // --------------------------------------------------

        // Initially, every node contributes itself.
        Arrays.fill(count, 1);

        // Process children before their parents.
        for (int i = n - 1; i >= 0; i--) {

            int node = order[i];

            if (parent[node] == -2) {
                continue;
            }

            int p = parent[node];

            // Add child's subtree size to parent's subtree.
            count[p] += count[node];

            // Every node in child's subtree is one edge
            // farther from parent than from child.
            //
            // Therefore, contribution to root's distance
            // sum can be calculated using:
            //
            // answer[parent] += answer[child] + count[child]
            //
            // We only need this accumulation for node 0.
            answer[p] += answer[node] + count[node];
        }

        // At this point:
        //
        // count[u] contains the subtree size of every node.
        //
        // answer[0] contains the sum of distances from root 0
        // to all nodes.
        //
        // Example:
        //
        //       0
        //      / \
        //     1   2
        //        /|\
        //       3 4 5
        //
        // count = [6, 1, 4, 1, 1, 1]
        //
        // answer[0] = 8

        // --------------------------------------------------
        // STEP 5: SECOND DP - PREORDER / REROOTING
        // --------------------------------------------------

        // Process parents before their children.
        for (int i = 0; i < n; i++) {

            int node = order[i];

            for (int neighbor : graph.get(node)) {

                // Only process actual children.
                if (neighbor == parent[node]) {
                    continue;
                }

                // Rerooting formula:
                //
                // answer[child] =
                //     answer[parent] + n - 2 * count[child]
                //
                // Why?
                //
                // Moving root from parent to child:
                //
                // 1. Nodes inside child's subtree become
                //    one edge closer.
                //
                //    Distance decreases by count[child].
                //
                // 2. All remaining nodes become one edge
                //    farther.
                //
                //    Distance increases by n - count[child].
                //
                // Net change:
                //
                // (n - count[child]) - count[child]
                //
                // = n - 2 * count[child]

                answer[neighbor] =
                    answer[node] + n - 2 * count[neighbor];
            }
        }

        return answer;

        /*
         * TIME COMPLEXITY:
         *
         * 1. Building adjacency list:
         *    O(V + E) = O(n).
         *
         * 2. Building traversal order:
         *    Every node and edge is visited a constant
         *    number of times.
         *    O(n).
         *
         * 3. Postorder DP:
         *    Every node is processed once.
         *    O(n).
         *
         * 4. Preorder DP:
         *    Every node and edge is processed once.
         *    O(n).
         *
         * TOTAL TIME:
         * O(n) + O(n) + O(n) + O(n) = O(n).
         *
         * SPACE COMPLEXITY:
         *
         * Adjacency list: O(n).
         * Parent array: O(n).
         * Subtree size array: O(n).
         * Answer array: O(n).
         * Traversal order: O(n).
         * Explicit DFS stack: O(n).
         *
         * TOTAL AUXILIARY SPACE: O(n).
         *
         * WHY IS THIS OPTIMAL?
         *
         * The input itself contains O(n) edges.
         * Therefore, we cannot do better than O(n)
         * asymptotically when reading the input.
         *
         * This solution achieves O(n).
         *
         * ITERATIVE DFS ALSO AVOIDS:
         * Java StackOverflowError on a skewed tree
         * whose height can reach 30,000.
         */
    }
}

```

## **Approach 3: Recursive two-pass DFS**

This is the most concise implementation and is often the easiest to explain on a whiteboard.

However, it has a recursion-depth risk in Java.

```java

import java.util.*;

class SolutionRecursive {

    private List<List<Integer>> graph;

    private int[] count;
    private int[] answer;

    public int[] sumOfDistancesInTree(int n, int[][] edges) {

        graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int[] edge : edges) {

            int u = edge[0];
            int v = edge[1];

            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        count = new int[n];
        answer = new int[n];

        // First DFS:
        // Calculate subtree sizes and answer[0].
        postorder(0, -1);

        // Second DFS:
        // Calculate answers for every other node.
        preorder(0, -1, n);

        return answer;
    }

    private void postorder(int node, int parent) {

        // Every subtree contains its own root.
        count[node] = 1;

        for (int child : graph.get(node)) {

            if (child == parent) {
                continue;
            }

            // Calculate child's information first.
            postorder(child, node);

            // Add child's subtree size.
            count[node] += count[child];

            // Add child's contribution to parent's distance sum.
            answer[node] += answer[child] + count[child];
        }
    }

    private void preorder(int node, int parent, int n) {

        for (int child : graph.get(node)) {

            if (child == parent) {
                continue;
            }

            // Reroot from node to child.
            //
            // Nodes in child's subtree get closer by 1.
            // All other nodes get farther by 1.
            answer[child] =
                answer[node] + n - 2 * count[child];

            // Parent's answer is ready before child is processed.
            preorder(child, node, n);
        }
    }

    /*
     * TIME COMPLEXITY:
     *
     * Building adjacency list: O(n).
     * First DFS: O(n).
     * Second DFS: O(n).
     *
     * Total: O(n).
     *
     * SPACE COMPLEXITY:
     *
     * Adjacency list: O(n).
     * count array: O(n).
     * answer array: O(n).
     * Recursion stack: O(h), where h is tree height.
     *
     * Worst-case recursion depth: O(n).
     *
     * IMPORTANT:
     *
     * Although this implementation is elegant, a chain-shaped
     * tree with 30,000 nodes can cause StackOverflowError.
     *
     * Prefer the iterative implementation in production
     * Java when input constraints allow such tree depths.
     */
}

```

# **5. Dry run of the optimal approach**

Input:

```
int n = 6;

int[][] edges = {
    {0, 1},
    {0, 2},
    {2, 3},
    {2, 4},
    {2, 5}
};
```

Tree:

```
          0
         / \
        1   2
           /|\
          3 4 5
```

### **Step 1: First DFS — Calculate subtree sizes**

Initially:

```
count = [1, 1, 1, 1, 1, 1]
```

Process leaves first.

Node `1` contributes its subtree size to node `0`.

Node `3`, `4`, and `5` contribute their subtree sizes to node `2`.

Then node `2` contributes its entire subtree to node `0`.

Final subtree sizes:

```
count = [6, 1, 4, 1, 1, 1]
```

### **Step 2: Calculate answer[0]**

The distances from node `0` are:

```
Node 1: 1
Node 2: 1
Node 3: 2
Node 4: 2
Node 5: 2
```

Therefore:

```
answer[0] = 8
```

### **Step 3: Second DFS — Rerooting**

Use:

\\[ answer[child] = answer[parent] + n - 2 \times count[child] \\]

For node `1`:

\\[ answer[1] = 8 + 6 - 2(1) \\]

\\[ answer[1] = 12 \\]

For node `2`:

\\[ answer[2] = 8 + 6 - 2(4) \\]

\\[ answer[2] = 6 \\]

For node `3`:

\\[ answer[3] = 6 + 6 - 2(1) \\]

\\[ answer[3] = 10 \\]

Similarly:

\\[ answer[4] = 10 \\]

\\[ answer[5] = 10 \\]

Final result:

```
answer = [8, 12, 6, 10, 10, 10]
```

# **6. Complexity comparison**

| Approach               | Time Complexity | Space Complexity | Recommendation           |
| ---------------------- | --------------- | ---------------- | ------------------------ |
| BFS from every node    | O(n²)           | O(n)             | Brute force              |
| Recursive two-pass DFS | O(n)            | O(n)             | Elegant, recursion risk  |
| Iterative two-pass DFS | O(n)            | O(n)             | Best Java implementation |

# **7. Interviewer follow-up questions**

### **Q1. Why do we need two DFS traversals?**

**Answer:**

The first DFS calculates subtree sizes and the answer for the initial root.

The second DFS uses the already calculated information to derive answers for every other node using the rerooting formula.

Without the second DFS, we only know the answer for node `0`.

### **Q2. Why does the rerooting formula work?**

\\[ answer[child] = answer[parent] + n - 2 \times count[child] \\]

**Answer:**

When moving the root from parent to child:

- Every node in the child's subtree gets one edge closer.
- Every node outside the child's subtree gets one edge farther.

Therefore:

\\[ \Delta = (n-count[child])-count[child] \\]

\\[ \Delta = n-2count[child] \\]

### **Q3. Why do we use postorder for the first DFS?**

**Answer:**

A parent's subtree size depends on its children's subtree sizes.

Therefore, children must be processed before their parent.

This is exactly what postorder traversal guarantees.

### **Q4. Why do we use preorder for the second DFS?**

**Answer:**

A child's answer depends on its parent's answer.

Therefore, we must calculate the parent before calculating its children.

Preorder traversal guarantees this.

### **Q5. Why is the answer array sufficient to calculate all remaining answers?**

**Answer:**

Because the distance-sum difference between two adjacent nodes depends only on:

- Total number of nodes `n`.
- Subtree size of the child.
- Previously calculated answer of the parent.

We don't need to know individual distances.

### **Q6. Can this algorithm work if the graph contains cycles?**

**Answer:**

Not directly.

The algorithm assumes a tree:

- Exactly one path exists between any two nodes.
- Every child belongs to exactly one parent.
- Subtree sizes form a well-defined partition.

For a general graph, this rerooting formula does not directly apply.

### **Q7. Can we solve this using DP on trees?**

**Answer:**

Yes. This problem is a classic example of **Tree DP with rerooting**.

We calculate information bottom-up and propagate answers top-down.

### **Q8. What is the maximum possible answer?**

For a tree containing `n` nodes, the maximum distance sum occurs at an endpoint of a chain:

\\[ answer\_{max} = 0+1+2+\dots+(n-1) \\]

\\[ = \frac{n(n-1)}{2} \\]

For \\(n=30000\\):

\\[ =449,985,000 \\]

This fits in Java's signed `int` range.

For larger constraints, use `long` for the answer and intermediate calculations.

# **8. Important patterns to remember**

This problem teaches three important interview patterns:

| Pattern              | What it teaches                                            |
| -------------------- | ---------------------------------------------------------- |
| Tree DP              | Calculate subtree information bottom-up                    |
| Rerooting DP         | Derive answers for other roots efficiently                 |
| Postorder + Preorder | Combine child information and propagate parent information |

**The most important formula to remember:**

\\[ \boxed{ans[child] = ans[parent] + n - 2 \times subtreeSize[child]} \\]

Whenever an interviewer asks you to calculate an aggregate value for every possible root of a tree, consider **Rerooting DP**.

Similar problems where this technique is useful:

- Sum of distances from every node.
- Maximum distance from every node.
- Sum of subtree contributions.
- Minimum total cost when choosing different tree roots.
- Counting paths or nodes relative to every possible root.

**Interview takeaway:** Don't run DFS/BFS independently from every node. Calculate one root's answer, then use the relationship between adjacent roots to derive all remaining answers in linear time.
