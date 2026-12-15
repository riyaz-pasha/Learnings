# **2360. Longest Cycle in a Graph**

**Difficulty:** Hard\
**Topic:** Graph, DFS, Traversal, Functional Graph, Cycle Detection

## **0. Simplify the problem statement**

We are given a directed graph containing `n` nodes.

The graph is represented using an array:

```
edges[i] = j;
```

This means there is a directed edge from node `i` to node `j`.

If:

```
edges[i] = -1;
```

Node `i` has no outgoing edge.

### **Important observation**

Every node has **at most one outgoing edge**.

For example:

```
edges = [3, 3, 4, 2, 3]
```

This represents:

```
0 ──→ 3
      ↑  ↘
      │   2
      │   ↓
      4 ←─┘

1 ──→ 3
```

More precisely, the cycle is:

```
2 → 4 → 3 → 2
```

Its length is `3`.

We need to return the length of the longest cycle.

If there are no cycles, return `-1`.

### **What makes this problem interesting?**

Unlike a general directed graph:

- A node cannot have multiple outgoing edges.
- Following a node's outgoing edge gives us at most one possible next node.
- Every traversal behaves like following a linked list.
- A connected component can contain at most one cycle.

This special structure allows us to solve the problem in **O(N) time**.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

**Q1. Can a node have multiple outgoing edges?**

No. Every node has at most one outgoing edge.

Why clarify?

This is the most important constraint. It means we don't need a general adjacency list or complicated graph traversal.

**Q2. Can a node have no outgoing edge?**

Yes. `edges[i] == -1` means there is no outgoing edge.

Why clarify?

We must terminate traversal when we encounter `-1`.

**Q3. Can a cycle contain a single node?**

The given constraints say `edges[i] != i`, so self-loops are impossible.

Why clarify?

This helps us understand the minimum possible cycle length.

**Q4. Can multiple disconnected components contain cycles?**

Yes.

Why clarify?

We need to examine every component and return the longest cycle, not simply the first cycle discovered.

**Q5. Can the graph contain nodes that lead into a cycle without belonging to it?**

Yes.

For example:

```
0 → 1 → 2 → 3
        ↑   ↓
        └───┘
```

Why clarify?

We must distinguish between the nodes leading into a cycle and the nodes actually belonging to the cycle.

## **2. Core intuition: Think of a directed graph as linked lists**

The most important mental model:

**Every node points to at most one other node.**

Imagine starting at any node and repeatedly following its outgoing edge.

There are only two possibilities:

1. We eventually reach `-1` or a previously visited node.
2. We reach a node that belongs to a cycle.

For example:

```
0 → 1 → 2 → 3 → 4
        ↑       ↓
        └───────┘
```

Starting from node `0`:

```
0 → 1 → 2 → 3 → 4 → 2
```

We revisit node `2`.

Therefore, a cycle exists:

```
2 → 3 → 4 → 2
```

Its length is:

```
4 - 2 = 2
```

Wait! This is where an important detail comes in.

We cannot calculate cycle length using node values.

We must calculate it using the **positions at which nodes were visited**.

If the traversal order is:

| Node | Visit position |
| ---- | -------------- |
| 0    | 0              |
| 1    | 1              |
| 2    | 2              |
| 3    | 3              |
| 4    | 4              |

When we revisit node `2` at position `5`:

```
Cycle length = Current position - First visit position
             = 5 - 2
             = 3
```

That is the fundamental idea behind the optimal solution.

### **Visual representation**

\#chatgpt-mermaid-\_r_cb8\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_cb8\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_cb8\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_cb8\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_cb8\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_cb8\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_cb8\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_cb8\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_cb8\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_cb8\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cb8\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cb8\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_cb8\_ p{margin:0;}#chatgpt-mermaid-\_r_cb8\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_cb8\_ .label text,#chatgpt-mermaid-\_r_cb8\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ .node rect,#chatgpt-mermaid-\_r_cb8\_ .node circle,#chatgpt-mermaid-\_r_cb8\_ .node ellipse,#chatgpt-mermaid-\_r_cb8\_ .node polygon,#chatgpt-mermaid-\_r_cb8\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .rough-node .label text,#chatgpt-mermaid-\_r_cb8\_ .node .label text,#chatgpt-mermaid-\_r_cb8\_ .image-shape .label,#chatgpt-mermaid-\_r_cb8\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_cb8\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .rough-node .label,#chatgpt-mermaid-\_r_cb8\_ .node .label,#chatgpt-mermaid-\_r_cb8\_ .image-shape .label,#chatgpt-mermaid-\_r_cb8\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_cb8\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_cb8\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cb8\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cb8\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_cb8\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_cb8\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_cb8\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_cb8\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_cb8\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_cb8\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_cb8\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_cb8\_ .icon-shape,#chatgpt-mermaid-\_r_cb8\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_cb8\_ .icon-shape p,#chatgpt-mermaid-\_r_cb8\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_cb8\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_cb8\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_cb8\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_cb8\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_cb8\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_cb8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_cb8\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_cb8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_cb8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cb8\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_cb8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_cb8\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_cb8\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_cb8\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_cb8\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_cb8\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .node rect,#chatgpt-mermaid-\_r_cb8\_ .node circle,#chatgpt-mermaid-\_r_cb8\_ .node ellipse,#chatgpt-mermaid-\_r_cb8\_ .node polygon,#chatgpt-mermaid-\_r_cb8\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_cb8\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_cb8\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_cb8\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_cb8\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_cb8\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Start at nodeIs current node -1?Stop traversalWas this node visited before?Record visit positionMove to next nodeCalculate cycle lengthUpdate maximum cycleYesNoNoYes

# **3. All possible approaches**

We will discuss three approaches:

1. Brute Force: Start traversal from every node.
2. DFS with three-state cycle detection.
3. Optimal: Global visited array + traversal timestamps.

## **Approach 1: Brute Force — Start traversal from every node**

### **Intuition**

For every node:

1. Start traversing from that node.
2. Maintain a set of nodes visited during this traversal.
3. If we revisit a node, a cycle exists.
4. Calculate the cycle length.
5. Update the maximum.

The problem is that we repeat the same traversals many times.

For example:

```
0 → 1 → 2 → 3 → 4 → 2
```

Starting from `0`, we discover the cycle.

Starting from `1`, we discover the same cycle again.

Starting from `2`, we discover it again.

This is unnecessary repeated work.

### **Java 24 implementation**

```java
import java.util.*;

class Solution {

    public int longestCycle(int[] edges) {

        int n = edges.length;

        int longestCycle = -1;

        // Start a completely independent traversal from every node.
        for (int start = 0; start < n; start++) {

            // Stores nodes visited during THIS traversal.
            // We need the first visit position to calculate cycle length.
            Map<Integer, Integer> visited = new HashMap<>();

            int current = start;
            int position = 0;

            while (current != -1) {

                // If the current node was already visited in this traversal,
                // we have discovered a cycle.
                if (visited.containsKey(current)) {

                    // The difference between the current position and
                    // the first visit position gives the cycle length.
                    int cycleLength =
                            position - visited.get(current);

                    longestCycle =
                            Math.max(longestCycle, cycleLength);

                    break;
                }

                // Record the position at which this node was visited.
                visited.put(current, position);

                position++;

                // Follow the only outgoing edge.
                current = edges[current];
            }
        }

        return longestCycle;
    }
}
```

### **Complexity analysis**

Let `N` be the number of nodes.

- We start traversal from every node: `N` traversals.
- Each traversal can visit up to `N` nodes.
- Therefore, worst-case time complexity is `O(N²)`.
- Each traversal maintains a map containing up to `N` nodes.

**Time Complexity: O(N²)**

**Auxiliary Space Complexity: O(N)**

### **Why is this not optimal?**

We repeatedly explore the same nodes.

We need a way to remember which nodes have already been processed globally.

## **Approach 2: DFS with three-state cycle detection**

### **Intuition**

We can improve the brute-force approach by introducing three states.

| State | Meaning                  |
| ----- | ------------------------ |
| 0     | Not visited              |
| 1     | Currently being explored |
| 2     | Completely processed     |

These states help us distinguish between:

- A node never visited before.
- A node belonging to the current DFS path.
- A node processed during an earlier traversal.

### **Why do we need three states?**

Consider:

```
0 → 1 → 2 → 3 → 4
        ↑       ↓
        └───────┘
```

While exploring:

```
0 → 1 → 2 → 3 → 4
```

All these nodes are currently being explored.

If we encounter node `2` again, we have discovered a cycle because node `2` is still in the current DFS path.

But suppose another traversal encounters node `3`, which has already been completely processed.

That does not mean we discovered a new cycle.

Therefore, we need three states.

### **Java 24 implementation**

```java
class Solution {

    private int[] edges;

    private int[] state;

    // Records the depth/position at which each node
    // was entered during the current DFS traversal.
    private int[] depth;

    private int longestCycle = -1;

    public int longestCycle(int[] edges) {

        this.edges = edges;

        int n = edges.length;

        state = new int[n];

        depth = new int[n];

        // Explore every unvisited component.
        for (int node = 0; node < n; node++) {

            if (state[node] == 0) {

                dfs(node, 0);
            }
        }

        return longestCycle;
    }

    private void dfs(int node, int currentDepth) {

        // Mark this node as currently being explored.
        state[node] = 1;

        // Record its position in the current DFS path.
        depth[node] = currentDepth;

        int next = edges[node];

        if (next != -1) {

            if (state[next] == 0) {

                // Never visited before:
                // Continue DFS with increased depth.
                dfs(next, currentDepth + 1);

            } else if (state[next] == 1) {

                // The next node is currently in the DFS path.
                // Therefore, we have found a cycle.
                //
                // Example:
                // 0 -> 1 -> 2 -> 3 -> 2
                //
                // depth[3] = 3
                // depth[2] = 2
                //
                // Cycle length = 3 - 2 + 1 = 2
                //
                // More generally:
                // currentDepth - depth[next] + 1

                int cycleLength =
                        currentDepth - depth[next] + 1;

                longestCycle =
                        Math.max(longestCycle, cycleLength);
            }

            // If state[next] == 2:
            // This node belongs to an already completed traversal.
            // It cannot produce a new cycle in our current path.
        }

        // Mark this node as completely processed.
        state[node] = 2;
    }
}
```

### **Complexity analysis**

- Every node is entered into DFS at most once.
- Every node has at most one outgoing edge.
- Therefore, each node processes at most one edge.

**Time Complexity: O(N)**

**Auxiliary Space Complexity: O(N)**

The additional space comes from:

- `state[]`: O(N)
- `depth[]`: O(N)
- Recursive call stack: O(N) in the worst case.

### **Important limitation**

Java does not guarantee sufficient stack space for a recursion depth of `100,000`.

A long chain can cause:

```
StackOverflowError
```

Therefore, although this approach has optimal asymptotic complexity, an iterative solution is safer in Java.

# **Approach 3: Optimal — Global visited array + traversal timestamps**

This is the approach I would recommend implementing in an interview.

### **Core intuition**

We need two arrays:

**1.&#x20;**`visited[]`

Tells us whether a node has already been visited in any previous traversal.

This prevents repeated work.

**2.&#x20;**`visitTime[]`

Stores the traversal timestamp at which a node was first visited.

This allows us to calculate the length of a cycle when we encounter a node again during the same traversal.

### **The important trick**

We maintain a global timer.

Whenever we visit a node:

```
visitTime[current] = timer;
timer++;
```

Suppose we discover:

```
0 → 1 → 2 → 3 → 4 → 2
```

The timestamps are:

| Node | Timestamp |
| ---- | --------- |
| 0    | 0         |
| 1    | 1         |
| 2    | 2         |
| 3    | 3         |
| 4    | 4         |

When we reach node `2` again:

```
Current timer = 5
First visit time of node 2 = 2
```

Therefore:

```
Cycle length = 5 - 2 = 3
```

### **Why does this work?**

There are two possibilities when we encounter a globally visited node:

1. It belongs to the current traversal.
2. It belongs to a previous traversal.

In the first case, its timestamp allows us to calculate the cycle length.

In the second case, we must not calculate a cycle length.

How do we distinguish them?

We maintain a local `startTime` for every traversal.

If:

```
visitTime[current] >= startTime
```

the node was visited during the current traversal.

Otherwise, it belongs to an earlier traversal.

This is the key optimization.

### **Java 24 implementation — Recommended**

```java
class Solution {

    public int longestCycle(int[] edges) {

        int n = edges.length;

        // Global visited array:
        // Once a node is visited, we never need to explore it again.
        //
        // This is what prevents repeated traversal of the same nodes.
        boolean[] visited = new boolean[n];

        // Stores the global timestamp at which each node was visited.
        //
        // Example:
        // If visitTime[3] = 5, node 3 was visited at timestamp 5.
        //
        // We use timestamps instead of node values because
        // cycle length depends on traversal order, not node numbering.
        int[] visitTime = new int[n];

        // Global timestamp shared across all traversals.
        int timer = 0;

        // Stores the maximum cycle length discovered so far.
        int longestCycle = -1;

        // Start traversal from every node that has not been visited.
        for (int start = 0; start < n; start++) {

            // If already visited, this node was completely explored
            // as part of an earlier traversal.
            //
            // Starting another traversal from it would be redundant.
            if (visited[start]) {
                continue;
            }

            // Capture the timestamp at which this traversal begins.
            //
            // Any node visited at a timestamp >= startTime
            // belongs to the current traversal.
            int startTime = timer;

            int current = start;

            // Follow outgoing edges until:
            // 1. We encounter -1.
            // 2. We encounter an already visited node.
            while (current != -1 && !visited[current]) {

                // Mark the node as globally visited.
                visited[current] = true;

                // Record the timestamp of its first visit.
                visitTime[current] = timer;

                timer++;

                // Follow the only outgoing edge.
                current = edges[current];
            }

            // If current == -1:
            // We reached a node without an outgoing edge.
            // No cycle was discovered in this traversal.
            //
            // If visited[current] == true:
            // We encountered an already visited node.
            else {

                // Check whether this node was visited
                // during the CURRENT traversal.
                //
                // If yes, we found a cycle.
                //
                // If no, it belongs to an earlier traversal,
                // so it cannot indicate a new cycle here.
                if (visitTime[current] >= startTime) {

                    // The difference between the current timer
                    // and the first visit timestamp gives the
                    // number of nodes in the cycle.
                    //
                    // Example:
                    // Current timer = 5
                    // visitTime[2] = 2
                    //
                    // Cycle length = 5 - 2 = 3
                    int cycleLength =
                            timer - visitTime[current];

                    longestCycle =
                            Math.max(longestCycle, cycleLength);
                }
            }
        }

        return longestCycle;
    }
}
```

**Note:** Java does not allow an `else` block directly after a `while` loop. The following is the corrected, compilable implementation of the optimal approach:

```java
class Solution {

    public int longestCycle(int[] edges) {

        int n = edges.length;

        boolean[] visited = new boolean[n];

        int[] visitTime = new int[n];

        int timer = 0;

        int longestCycle = -1;

        for (int start = 0; start < n; start++) {

            if (visited[start]) {
                continue;
            }

            // Timestamp at which this traversal starts.
            int startTime = timer;

            int current = start;

            // Follow outgoing edges until we reach:
            // - A node with no outgoing edge.
            // - A node that was already visited.
            while (current != -1 && !visited[current]) {

                visited[current] = true;

                visitTime[current] = timer;

                timer++;

                current = edges[current];
            }

            // A cycle is possible only if we stopped because
            // we encountered an already visited node.
            if (current != -1) {

                // Was this node visited during the current traversal?
                if (visitTime[current] >= startTime) {

                    // Calculate the cycle length using timestamps.
                    int cycleLength =
                            timer - visitTime[current];

                    longestCycle =
                            Math.max(longestCycle, cycleLength);
                }
            }
        }

        return longestCycle;
    }
}
```

### **Complexity analysis**

Let `N` be the number of nodes.

**Time Complexity: O(N)**

Why?

- The outer loop considers each node once.
- Every node is marked visited at most once.
- Once visited, it is never explored again.
- Each node has at most one outgoing edge.
- Therefore, the total number of edge traversals is at most `N`.

Hence:

```
O(N) + O(N) = O(N)
```

**Auxiliary Space Complexity: O(N)**

We allocate:

- `visited[]`: O(N)
- `visitTime[]`: O(N)

There is no recursive call stack because the solution is iterative.

Total:

```
O(N)
```

This is the safest optimal solution for the given constraints.

# **4. Dry run of the optimal approach**

Consider:

```
edges = [3, 3, 4, 2, 3];
```

Initially:

```
visited   = [false, false, false, false, false]
visitTime = [0, 0, 0, 0, 0]
timer     = 0
answer    = -1
```

### **Traversal 1: Start at node 0**

Start:

```
startTime = 0
```

Follow the edges:

```
0 → 3 → 2 → 4 → 3
```

Record timestamps:

| Node | Timestamp |
| ---- | --------- |
| 0    | 0         |
| 3    | 1         |
| 2    | 2         |
| 4    | 3         |

Now:

```
current = 3
timer = 4
```

Node `3` has already been visited.

Check:

```
visitTime[3] >= startTime
```

```
1 >= 0
```

True.

Therefore, we found a cycle.

Calculate:

```
cycleLength = timer - visitTime[3]
            = 4 - 1
            = 3
```

Update:

```
answer = 3
```

The cycle is:

```
3 → 2 → 4 → 3
```

### **Traversal 2: Start at node 1**

Node `1` is not visited.

```
startTime = 4
```

Follow:

```
1 → 3
```

Node `3` is already visited.

Check:

```
visitTime[3] >= startTime
```

```
1 >= 4
```

False.

Therefore, node `3` belongs to an earlier traversal.

We must not calculate a cycle again.

The answer remains:

```
3
```

### **Remaining nodes**

Nodes `2`, `3`, and `4` are already visited, so we skip them.

Final result:

```
3
```

# **5. Edge cases to watch out for**

### **Case 1: No cycle**

```
edges = [2, -1, 3, 1];
```

Graph:

```
0 → 2 → 3 → 1
```

Node `1` points to `-1`.

Output:

```
-1
```

### **Case 2: Entire graph is one cycle**

```
edges = [1, 2, 3, 0];
```

Graph:

```
0 → 1 → 2 → 3
↑           ↓
└───────────┘
```

Output:

```
4
```

### **Case 3: Multiple independent cycles**

```
edges = [1, 0, 3, 2, -1];
```

Graph:

```
0 ↔ 1

2 ↔ 3

4
```

Both cycles have length `2`.

Output:

```
2
```

### **Case 4: A chain leading into a cycle**

```
edges = [1, 2, 3, 4, 2];
```

Graph:

```
0 → 1 → 2 → 3 → 4
        ↑       ↓
        └───────┘
```

The cycle is:

```
2 → 3 → 4 → 2
```

Output:

```
3
```

Remember that nodes `0` and `1` are not part of the cycle.

### **Case 5: One cycle with an incoming chain from another component**

```
edges = [1, 2, 3, 4, 2, 6, -1];
```

The cycle:

```
2 → 3 → 4 → 2
```

The other chain:

```
5 → 6 → -1
```

Output:

```
3
```

# **6. Interviewer follow-up questions**

### **Q1. Why can't we simply use a boolean visited array to calculate cycle length?**

A boolean array tells us whether a node was visited, but it does not tell us when it was visited.

For example:

```
0 → 1 → 2 → 3 → 2
```

When we revisit node `2`, we need to know its original position to calculate the cycle length.

That's why we maintain:

```
int[] visitTime;
```

### **Q2. Why do we need&#x20;**`startTime`**?**

Because a previously visited node might belong to an earlier traversal.

Consider:

```
0 → 1 → 2 → 3 → 2

4 → 3
```

Suppose we start at `4` after processing the first component.

We reach node `3`, but it belongs to the previous traversal.

Without `startTime`, we might incorrectly identify an existing cycle as a newly discovered cycle.

The condition:

```
visitTime[current] >= startTime
```

solves this problem.

### **Q3. Why is the global timer never reset?**

The timer provides globally unique timestamps.

Every node receives a unique timestamp when first visited.

Resetting the timer would make timestamps from different traversals ambiguous.

### **Q4. Why is the time complexity O(N), not O(N²)?**

Because of the global visited array.

Each node is processed at most once.

Even though we have an outer loop and an inner loop, the inner loop does not execute `N` times for every outer iteration.

Across the entire algorithm, the total number of successful inner-loop iterations is at most `N`.

Therefore:

```
O(N)
```

### **Q5. Can we solve this using Kahn's Algorithm (Topological Sorting)?**

Yes!

This is another interesting solution.

Since every node has at most one outgoing edge, we can calculate the indegree of each node.

Then:

1. Add all nodes with indegree `0` to a queue.
2. Remove them one by one.
3. Decrease the indegree of their outgoing neighbors.
4. Add neighbors whose indegree becomes `0`.
5. After processing, nodes with nonzero indegree belong to cycles.
6. Traverse those remaining nodes to calculate cycle lengths.

This works because repeatedly removing indegree-zero nodes eliminates all nodes that cannot belong to a cycle.

### **Java 24 implementation — Kahn's Algorithm**

```java
import java.util.*;

class Solution {

    public int longestCycle(int[] edges) {

        int n = edges.length;

        int[] indegree = new int[n];

        // Calculate the indegree of every node.
        for (int node = 0; node < n; node++) {

            int next = edges[node];

            if (next != -1) {
                indegree[next]++;
            }
        }

        // Queue contains nodes that cannot belong to a cycle
        // because they currently have no incoming edges.
        Queue<Integer> queue = new ArrayDeque<>();

        for (int node = 0; node < n; node++) {

            if (indegree[node] == 0) {
                queue.offer(node);
            }
        }

        // Remove all nodes that cannot be part of a cycle.
        while (!queue.isEmpty()) {

            int node = queue.poll();

            int next = edges[node];

            if (next != -1) {

                indegree[next]--;

                // Once indegree becomes zero,
                // this node also cannot belong to a cycle.
                if (indegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }

        // All nodes with indegree > 0 now belong to cycles.
        // We need to count the length of each remaining cycle.
        boolean[] visited = new boolean[n];

        int longestCycle = -1;

        for (int node = 0; node < n; node++) {

            // Skip nodes removed by Kahn's algorithm
            // and nodes belonging to already counted cycles.
            if (indegree[node] == 0 || visited[node]) {
                continue;
            }

            int current = node;

            int cycleLength = 0;

            // Traverse the remaining cycle.
            do {

                visited[current] = true;

                cycleLength++;

                current = edges[current];

            } while (current != node);

            longestCycle =
                    Math.max(longestCycle, cycleLength);
        }

        return longestCycle;
    }
}
```

**Time Complexity: O(N)**

- Calculating indegrees: O(N).
- Kahn's algorithm: O(N).
- Counting remaining cycles: O(N).

**Auxiliary Space Complexity: O(N)**

For the indegree array, queue, and visited array.

# **7. Final comparison of approaches**

| Approach          | Time Complexity | Space Complexity | Recommendation           |
| ----------------- | --------------- | ---------------- | ------------------------ |
| Brute Force       | O(N²)           | O(N)             | Not recommended          |
| DFS with 3 states | O(N)            | O(N)             | Good, but recursion risk |
| Global timestamps | O(N)            | O(N)             | Best choice              |
| Kahn's Algorithm  | O(N)            | O(N)             | Excellent alternative    |

## **8. What I would say in the interview**

"I notice that every node has at most one outgoing edge, which means this is a functional graph.

Instead of using a general graph cycle-detection algorithm, I can follow the outgoing edge from each unvisited node.

I'll maintain a global visited array to ensure that every node is processed only once.

I'll also maintain a timestamp array that records when each node was first visited.

For every new traversal, I'll record its starting timestamp.

If I encounter an already visited node, I'll check whether its timestamp belongs to the current traversal.

If it does, we've discovered a cycle, and its length is simply the current global timer minus the node's first visit timestamp.

Finally, I'll update the maximum cycle length.

Since every node is visited at most once, the total time complexity is O(N), and the auxiliary space complexity is O(N).

I'll prefer this iterative implementation over recursive DFS because the constraints allow up to 100,000 nodes, which could cause stack overflow in Java."

**My recommendation:** Master the global timestamp approach first. It is concise, iterative, optimal, and demonstrates a particularly useful graph pattern: distinguishing nodes visited in the current traversal from nodes visited in previous traversals.
