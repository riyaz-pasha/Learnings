# **2608. Shortest Cycle in a Graph**

**Difficulty:** Hard\
**Pattern:** Graph + BFS + Shortest Path + Cycle Detection

## **0. Simplify the problem statement**

We are given an **undirected, unweighted graph** with:

- `n` vertices numbered from `0` to `n - 1`.
- `edges`, representing connections between vertices.
- Every edge has a weight of `1` (because the graph is unweighted).
- No self-loops or duplicate edges.

We need to return the **length of the shortest cycle** in the graph.

If there are no cycles, return `-1`.

### **What does cycle length mean?**

The number of edges required to start at a vertex, travel through other vertices, and return to the starting vertex.

For example:

```
    0
   / \
  1---2
```

Cycle: `0 -> 1 -> 2 -> 0`

Length = `3` edges.

Another example:

```
0 --- 1 --- 2
```

There is no cycle, so return `-1`.

## **1. Clarifying questions to ask the interviewer**

| Question                                          | Why clarify?                                                                          |
| ------------------------------------------------- | ------------------------------------------------------------------------------------- |
| Is the graph directed or undirected?              | Determines how we construct adjacency lists and detect cycles. Here it is undirected. |
| Are edges weighted?                               | Determines whether BFS or Dijkstra is appropriate. Here every edge has equal weight.  |
| Can there be duplicate edges or self-loops?       | These can introduce special cycle cases. Both are excluded.                           |
| Can the graph be disconnected?                    | We must consider every connected component. Yes, it can be disconnected.              |
| What should we return if there is no cycle?       | We need to know the expected sentinel value. Here it is `-1`.                         |
| What is the maximum number of vertices and edges? | Helps select an algorithm. Both are at most `1000`, making repeated BFS practical.    |

## **2. Core intuition: BFS from every vertex**

The optimal approach for this problem is:

**Run BFS starting from every vertex and use BFS to detect cycles.**

But why does this work?

Let's understand it step by step.

### **2.1 First, understand BFS**

BFS explores a graph level by level.

Suppose we start BFS from vertex `0`:

```
       0
      / \
     1   2
      \ /
       3
```

BFS levels:

```
Level 0: 0
Level 1: 1, 2
Level 2: 3
```

We maintain two arrays:

- `dist[node]`: Shortest distance from the BFS source.
- `parent[node]`: The vertex from which we discovered this node.

### **2.2 How can BFS detect a cycle?**

Consider this graph:

```
       0
      / \
     1---2
```

Start BFS from `0`.

Initially:

```
dist[0] = 0
parent[0] = -1
```

Process vertex `0`:

- Discover `1`, so `dist[1] = 1`, `parent[1] = 0`.
- Discover `2`, so `dist[2] = 1`, `parent[2] = 0`.

Now process vertex `1`.

Its neighbors are:

- `0`: This is its parent. Ignore it.
- `2`: Already visited!

This indicates a cycle.

Why?

Because we have discovered another path connecting two already-reached vertices.

The cycle length is:

\\[ dist[1] + dist[2] + 1 \\]

\\[ = 1 + 1 + 1 = 3 \\]

The additional `1` represents the edge connecting vertices `1` and `2`.

### **2.3 Why do we need the parent array?**

This is especially important for an undirected graph.

Consider:

```
0 --- 1
```

When BFS starts from `0`:

- We discover `1` from `0`.
- When processing `1`, we encounter `0` again.

Is this a cycle?

No!

It is simply the same undirected edge being traversed in the opposite direction.

Therefore:

```
if (neighbor == parent[node]) {
    continue;
}
```

We ignore the edge through which we arrived.

If a neighbor has already been visited and is not the current node's parent, we have found a cycle.

### **2.4 Why BFS from every vertex?**

A BFS from one source only discovers cycles reachable from that source.

Consider:

```
Component 1:       Component 2:

   0                  3
  / \                / \
 1---2              4---5
```

Both components contain cycles.

If we only start BFS from `0`, we won't discover the cycle in the second component.

Therefore, we start BFS from every vertex.

Additionally, starting from different vertices can expose different cycles and produce different candidate lengths.

We maintain a global minimum.

### **2.5 The cycle length formula**

Suppose BFS starts from source `s`.

We discover an already-visited neighbor `v` while processing vertex `u`.

Provided `v` is not the parent of `u`, the cycle candidate is:

\\[ \boxed{dist[u] + dist[v] + 1} \\]

Why?

The two BFS tree paths connect both vertices to the source:

```
          Source
          /    \
         ...   ...
          |     |
          u --- v
```

The path from the source to `u` has `dist[u]` edges.

The path from the source to `v` has `dist[v]` edges.

The edge connecting `u` and `v` contributes one additional edge.

Thus:

\\[ CycleLength = dist[u] + dist[v] + 1 \\]

We calculate this for every detected cycle and maintain the smallest answer.

## **3. Visualize the algorithm**

\#chatgpt-mermaid-\_r_d79\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_d79\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_d79\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_d79\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_d79\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_d79\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_d79\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_d79\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_d79\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_d79\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_d79\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_d79\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_d79\_ p{margin:0;}#chatgpt-mermaid-\_r_d79\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_d79\_ .label text,#chatgpt-mermaid-\_r_d79\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ .node rect,#chatgpt-mermaid-\_r_d79\_ .node circle,#chatgpt-mermaid-\_r_d79\_ .node ellipse,#chatgpt-mermaid-\_r_d79\_ .node polygon,#chatgpt-mermaid-\_r_d79\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .rough-node .label text,#chatgpt-mermaid-\_r_d79\_ .node .label text,#chatgpt-mermaid-\_r_d79\_ .image-shape .label,#chatgpt-mermaid-\_r_d79\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_d79\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .rough-node .label,#chatgpt-mermaid-\_r_d79\_ .node .label,#chatgpt-mermaid-\_r_d79\_ .image-shape .label,#chatgpt-mermaid-\_r_d79\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_d79\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_d79\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_d79\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_d79\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_d79\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_d79\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_d79\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_d79\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_d79\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_d79\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_d79\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_d79\_ .icon-shape,#chatgpt-mermaid-\_r_d79\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_d79\_ .icon-shape p,#chatgpt-mermaid-\_r_d79\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_d79\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_d79\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_d79\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_d79\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_d79\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_d79\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_d79\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_d79\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_d79\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_d79\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_d79\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_d79\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_d79\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_d79\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_d79\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_d79\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .node rect,#chatgpt-mermaid-\_r_d79\_ .node circle,#chatgpt-mermaid-\_r_d79\_ .node ellipse,#chatgpt-mermaid-\_r_d79\_ .node polygon,#chatgpt-mermaid-\_r_d79\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_d79\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_d79\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_d79\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_d79\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_d79\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Build adjacency listInitialize answer = infinityChoose every vertex as BFSsourceInitialize distance and parentarraysRun BFSNeighbor is parent?Ignore edgeNeighbor visited?Set distance and parent;enqueueCalculate dist[u] + dist[v] + 1Update minimum cyclelengthQueue empty?More BFS sources?Answer is infinity?Return -1Return answerYesNoNoYesNoYesYesNoYesNo

# **4. All possible solutions**

We will explore three approaches:

1. Brute Force: Enumerate cycles using DFS.
2. BFS from every vertex: Find shortest cycles.
3. BFS with pruning: Stop searches that cannot improve the current answer.

The second approach is the standard optimal solution for the expected constraints. The third is a useful practical optimization.

## **Approach 1: Brute Force using DFS**

### **Intuition**

We can enumerate simple cycles using DFS.

For every starting vertex:

1. Start DFS.
2. Keep track of visited vertices in the current path.
3. If we encounter the starting vertex again after traversing at least three edges, we have found a cycle.
4. Track the minimum cycle length.

We must avoid counting the same undirected cycle multiple times.

One way is to only explore vertices greater than the starting vertex. This ensures that the starting vertex is the smallest vertex in the cycle.

### **Java 24 implementation**

```java
class Solution {

    private int answer;

    public int findShortestCycle(int n, int[][] edges) {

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

        answer = Integer.MAX_VALUE;

        // Try every vertex as the smallest vertex of a cycle.
        for (int start = 0; start < n; start++) {

            boolean[] visited = new boolean[n];

            visited[start] = true;

            dfs(start, start, 0, visited, graph);
        }

        return answer == Integer.MAX_VALUE ? -1 : answer;
    }

    private void dfs(
            int start,
            int current,
            int length,
            boolean[] visited,
            List<List<Integer>> graph
    ) {

        // A cycle must contain at least 3 edges because:
        // - There are no self-loops.
        // - There are no duplicate edges.
        //
        // We only close a cycle when we return to the start.
        for (int neighbor : graph.get(current)) {

            // Ensure start is the smallest vertex in this cycle.
            // This avoids exploring equivalent cycles from
            // multiple starting vertices.
            if (neighbor < start) {
                continue;
            }

            // Returning to the starting vertex closes a cycle.
            if (neighbor == start) {

                if (length + 1 >= 3) {
                    answer = Math.min(answer, length + 1);
                }

                continue;
            }

            // Never revisit an intermediate vertex.
            // Otherwise, we could generate non-simple walks.
            if (visited[neighbor]) {
                continue;
            }

            // Pruning: a longer path cannot improve the answer.
            if (length + 1 >= answer) {
                continue;
            }

            visited[neighbor] = true;

            dfs(
                start,
                neighbor,
                length + 1,
                visited,
                graph
            );

            // Backtracking: allow this vertex to participate
            // in another possible path.
            visited[neighbor] = false;
        }
    }
}
```

### **Complexity**

- **Time:** Exponential in the worst case. The algorithm enumerates simple paths and cycles, which can grow exponentially with the number of vertices.
- **Space:** \\(O(V + E)\\) for the adjacency list, plus \\(O(V)\\) for the visited array and recursion stack.

**Why not use this?**

Enumerating every possible simple cycle is unnecessary when we only need the shortest one.

## **Approach 2: BFS from every vertex (Recommended)**

This is the standard solution.

### **Java 24 implementation**

```java

class Solution {

    public int findShortestCycle(int n, int[][] edges) {

        /*
         * ============================================================
         * STEP 1: BUILD THE UNDIRECTED ADJACENCY LIST
         * ============================================================
         *
         * Every edge [u, v] represents a bidirectional connection.
         *
         * Therefore:
         * graph[u] contains v
         * graph[v] contains u
         *
         * Adjacency lists are preferable to an adjacency matrix here
         * because the graph can be sparse.
         *
         * Building the graph takes O(V + E) time and O(V + E) space.
         */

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

        /*
         * ============================================================
         * STEP 2: INITIALIZE THE GLOBAL MINIMUM
         * ============================================================
         *
         * We want the minimum cycle length across the entire graph.
         *
         * Integer.MAX_VALUE means that we haven't found any cycle yet.
         */

        int answer = Integer.MAX_VALUE;

        /*
         * ============================================================
         * STEP 3: RUN BFS FROM EVERY VERTEX
         * ============================================================
         *
         * Why every vertex?
         *
         * A graph may contain multiple disconnected components.
         * Furthermore, different BFS sources can expose different
         * candidate cycles.
         *
         * Starting BFS from every vertex ensures that we consider
         * every possible shortest cycle.
         */

        for (int source = 0; source < n; source++) {

            /*
             * dist[v]:
             * Shortest distance from source to vertex v.
             *
             * -1 means the vertex hasn't been visited.
             */

            int[] dist = new int[n];

            Arrays.fill(dist, -1);

            /*
             * parent[v]:
             * The vertex from which v was first discovered.
             *
             * We need this because an undirected edge appears in
             * both adjacency lists.
             *
             * Without ignoring the parent edge, every ordinary
             * tree edge would incorrectly look like a cycle.
             */

            int[] parent = new int[n];

            Arrays.fill(parent, -1);

            /*
             * BFS initialization:
             *
             * Source has distance zero.
             * Source has no parent.
             */

            Queue<Integer> queue = new ArrayDeque<>();

            queue.offer(source);

            dist[source] = 0;

            /*
             * ========================================================
             * STEP 4: PERFORM BFS
             * ========================================================
             */

            while (!queue.isEmpty()) {

                int current = queue.poll();

                /*
                 * Explore all neighbors of the current vertex.
                 */

                for (int neighbor : graph.get(current)) {

                    /*
                     * CASE 1:
                     * Ignore the edge connecting current to its parent.
                     *
                     * In an undirected graph, this edge is visible
                     * from both directions.
                     *
                     * It does not represent a cycle.
                     */

                    if (neighbor == parent[current]) {
                        continue;
                    }

                    /*
                     * CASE 2:
                     * Neighbor has never been visited.
                     *
                     * Discover it and add it to the BFS queue.
                     *
                     * Its distance is exactly one more than the
                     * current vertex's distance.
                     */

                    if (dist[neighbor] == -1) {

                        dist[neighbor] = dist[current] + 1;

                        parent[neighbor] = current;

                        queue.offer(neighbor);

                    } else {

                        /*
                         * CASE 3:
                         * Neighbor is already visited and isn't
                         * the parent of current.
                         *
                         * We found a non-tree edge.
                         *
                         * This edge, combined with the two BFS-tree
                         * paths from source, forms a cycle candidate.
                         *
                         * Cycle length:
                         *
                         * dist[current]
                         *     +
                         * dist[neighbor]
                         *     +
                         * 1 (the edge current <-> neighbor)
                         *
                         * We update the global minimum.
                         */

                        int cycleLength =
                                dist[current] + dist[neighbor] + 1;

                        answer = Math.min(answer, cycleLength);
                    }
                }
            }
        }

        /*
         * ============================================================
         * STEP 5: RETURN THE RESULT
         * ============================================================
         *
         * If answer was never updated, no cycle exists.
         * Otherwise, return the minimum cycle length discovered.
         */

        return answer == Integer.MAX_VALUE ? -1 : answer;
    }
}

```

### **Complexity analysis**

Let:

- \\(V\\) = number of vertices.
- \\(E\\) = number of edges.

**Building adjacency list:**

\\[ O(V+E) \\]

**One BFS:**

- Every vertex is visited at most once.
- Every undirected edge is examined from both endpoints.
- Total: \\(O(V+E)\\).

**Running BFS from every vertex:**

\\[ V \times O(V+E) \\]

Therefore:

\\[ \boxed{Time = O(V(V+E))} \\]

Space:

- Adjacency list: \\(O(V+E)\\).
- Distance array: \\(O(V)\\).
- Parent array: \\(O(V)\\).
- BFS queue: \\(O(V)\\).

Therefore:

\\[ \boxed{Space = O(V+E)} \\]

For the given constraints:

\\[ V \leq 1000,\quad E \leq 1000 \\]

This approach is efficient enough.

## **Approach 3: BFS with pruning**

We can improve the practical running time by avoiding BFS searches that cannot possibly improve our current answer.

### **Core intuition**

Suppose we have already found a cycle of length `3`.

Can a BFS find a cycle shorter than `3`?

No.

A simple cycle in this graph must contain at least three edges.

Therefore, we can immediately return `3`.

More generally, suppose the current best answer is `5`.

If the BFS has reached a vertex at distance `3`, any cycle involving a newly discovered vertex at that level or beyond may not improve the answer.

We can use the fact that every cycle candidate has length at least twice the current BFS depth plus one for a cross-edge between vertices at the same depth.

A straightforward safe pruning condition is:

```
if (dist[current] * 2 + 1 >= answer) {
    continue;
}
```

Why is this safe?

Any cycle detected while processing `current` has length at least:

\\[ dist[current] + dist[neighbor] + 1 \\]

Since BFS guarantees:

\\[ dist[neighbor] \geq dist[current] - 1 \\]

The minimum candidate is at least:

\\[ 2 \times dist[current] \\]

However, for a simpler implementation and easier correctness reasoning, we can use the following safe approach: stop processing a BFS source once its queue contains only vertices whose distances cannot improve the current best answer.

### **Java implementation with a simple pruning optimization**

```java
class Solution {

    public int findShortestCycle(int n, int[][] edges) {

        List<List<Integer>> graph = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int[] edge : edges) {
            graph.get(edge[0]).add(edge[1]);
            graph.get(edge[1]).add(edge[0]);
        }

        int answer = Integer.MAX_VALUE;

        for (int source = 0; source < n; source++) {

            int[] dist = new int[n];
            int[] parent = new int[n];

            Arrays.fill(dist, -1);
            Arrays.fill(parent, -1);

            Queue<Integer> queue = new ArrayDeque<>();

            queue.offer(source);
            dist[source] = 0;

            while (!queue.isEmpty()) {

                int current = queue.poll();

                /*
                 * Safe pruning:
                 *
                 * A neighbor of current has distance at least
                 * dist[current] - 1.
                 *
                 * Therefore, a cycle involving current has length
                 * at least 2 * dist[current].
                 *
                 * If this lower bound cannot improve answer,
                 * there is no reason to explore current's neighbors.
                 */

                if (2 * dist[current] >= answer) {
                    continue;
                }

                for (int neighbor : graph.get(current)) {

                    if (neighbor == parent[current]) {
                        continue;
                    }

                    if (dist[neighbor] == -1) {

                        dist[neighbor] = dist[current] + 1;
                        parent[neighbor] = current;

                        queue.offer(neighbor);

                    } else {

                        int cycleLength =
                                dist[current] + dist[neighbor] + 1;

                        answer = Math.min(answer, cycleLength);

                        // No valid cycle can be shorter than 3.
                        if (answer == 3) {
                            return 3;
                        }
                    }
                }
            }
        }

        return answer == Integer.MAX_VALUE ? -1 : answer;
    }
}
```

**Complexity:**

- Worst-case time: \\(O(V(V+E))\\).
- Space: \\(O(V+E)\\).

Pruning improves practical performance but does not improve the worst-case asymptotic complexity.

# **5. Important edge cases**

| Case                        | Input                            | Expected output      | Reason                       |
| --------------------------- | -------------------------------- | -------------------- | ---------------------------- |
| Triangle                    | `n=3, edges=[[0,1],[1,2],[2,0]]` | 3                    | Smallest possible cycle      |
| No cycle                    | `n=4, edges=[[0,1],[0,2]]`       | -1                   | Graph is acyclic             |
| Multiple cycles             | Two triangles                    | 3                    | Choose minimum               |
| Longer cycle                | `0-1-2-3-0`                      | 4                    | Four edges                   |
| Disconnected graph          | One tree and one triangle        | 3                    | Must consider all components |
| Cycle with a tail           | `0-1-2-0`, plus `2-3-4`          | 3                    | Tail doesn't change cycle    |
| Multiple overlapping cycles | Two cycles sharing an edge       | Minimum cycle length | Must compare all candidates  |

# **6. Dry run with Example 1**

Input:

```
n = 7;

edges = new int[][] {
    {0, 1},
    {1, 2},
    {2, 0},
    {3, 4},
    {4, 5},
    {5, 6},
    {6, 3}
};
```

Graph:

```
    0                  3
   / \                / \
  1---2              4---6
                     \ /
                      5
```

There are two disconnected components.

- Component 1 contains a cycle of length `3`.
- Component 2 contains a cycle of length `4`.

Let's start BFS from vertex `0`.

Initially:

```
dist   = [0, -1, -1, -1, -1, -1, -1]
parent = [-1, -1, -1, -1, -1, -1, -1]
```

Process vertex `0`:

Discover `1` and `2`.

```
dist   = [0, 1, 1, -1, -1, -1, -1]
parent = [-1, 0, 0, -1, -1, -1, -1]
```

Process vertex `1`:

- Neighbor `0`: Parent. Ignore.
- Neighbor `2`: Already visited.

Calculate:

\\[ 1+1+1=3 \\]

Update:

```
answer = 3
```

The algorithm continues with the other BFS sources and discovers the cycle of length `4` in the second component.

But the minimum remains:

```
answer = 3
```

Final output:

```
3
```

# **7. Interviewer follow-up questions and answers**

### **Q1. Why BFS instead of DFS?**

BFS finds shortest paths in an unweighted graph.

Since we need the shortest cycle, BFS provides shortest distances from each source.

DFS can detect cycles, but it does not guarantee that the first cycle discovered is the shortest.

### **Q2. Why do we run BFS from every vertex?**

A single BFS only explores the component containing its source.

Running BFS from every vertex ensures:

1. Disconnected components are considered.
2. Different cycles are discovered.
3. We can calculate the global minimum cycle length.

### **Q3. Why do we need the parent array?**

Because this is an undirected graph.

Every edge can be traversed in both directions.

Without ignoring the parent edge, the edge used to reach a vertex would incorrectly be considered a cycle.

### **Q4. Why is the cycle formula&#x20;**`dist[u] + dist[v] + 1`**?**

The BFS tree provides a path from the source to `u` and another path from the source to `v`.

The additional edge connecting `u` and `v` closes a cycle.

Therefore:

\\[ CycleLength = dist[u]+dist[v]+1 \\]

### **Q5. Can we use an adjacency matrix?**

Yes.

An adjacency matrix requires:

- Space: \\(O(V^2)\\).
- Building: \\(O(V^2+E)\\), depending on initialization.
- Each BFS can take \\(O(V^2)\\).

Repeated BFS would then take \\(O(V^3)\\).

An adjacency list is preferable for sparse graphs.

### **Q6. What if the graph is directed?**

The parent-based undirected cycle detection logic does not directly apply.

For directed graphs, we need a different approach, such as BFS from each vertex while tracking directed paths, or specialized shortest-cycle algorithms.

### **Q7. Can we use Union-Find?**

Union-Find can detect whether an undirected graph contains a cycle.

However, standard Union-Find does not directly tell us the shortest cycle length.

Therefore, it isn't sufficient for this problem.

### **Q8. Can we stop immediately when we find a cycle of length 3?**

Yes.

A simple cycle in this graph cannot have fewer than three edges because self-loops and duplicate edges are forbidden.

Therefore, `3` is the absolute minimum possible answer.

Once found, we can return immediately.

### **Q9. What is the optimal time complexity?**

The standard repeated-BFS solution takes:

\\[ \boxed{O(V(V+E))} \\]

Space complexity:

\\[ \boxed{O(V+E)} \\]

For this problem's constraints, this is the appropriate solution.

# **8. Final interview takeaway**

Remember this pattern:

**Shortest cycle in an unweighted undirected graph = BFS from every vertex + parent tracking.**

The three most important things to remember:

1. **Run BFS from every vertex:** A single BFS cannot guarantee the global shortest cycle.
2. **Track parent:** Ignore the edge through which we reached the current vertex.
3. **Calculate cycle length:**

\\[ \boxed{dist[u]+dist[v]+1} \\]

### **Recommended solution to present in an interview**

Use **Approach 2: BFS from every vertex**.

It is:

- Easy to explain.
- Correct for disconnected graphs.
- Efficient for the given constraints.
- Straightforward to implement and debug.

**One important distinction:** BFS detects candidate cycles using non-tree edges, but the first candidate found is not necessarily the shortest. Always maintain the global minimum rather than returning immediately (except when the absolute minimum `3` is found).
