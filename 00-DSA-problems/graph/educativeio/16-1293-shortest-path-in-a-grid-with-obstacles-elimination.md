# **1293. Shortest Path in a Grid with Obstacles Elimination**

**Difficulty:** Hard\
**Pattern:** Graph + BFS + State Space Search + Optimization

The optimal solution is **BFS with an additional state representing the number of obstacles eliminated**.

The important insight is that reaching the same cell with different remaining elimination budgets represents two different states. We cannot simply mark a cell as visited once, as we would in ordinary BFS.

## **0. Simplify the problem statement**

We are given a grid:

- `0` means an empty cell.
- `1` means an obstacle.
- We start at the top-left cell `(0, 0)`.
- We need to reach the bottom-right cell `(m-1, n-1)`.
- We can move in four directions: up, down, left, right.
- Each move costs exactly one step.
- We can eliminate at most `k` obstacles along our path.

Our goal is to return the **minimum number of steps** needed to reach the destination.

If we cannot reach it within the elimination budget, return `-1`.

### **Example**

```
grid = [
    [0, 0, 0],
    [1, 1, 0],
    [0, 0, 0],
    [0, 1, 1],
    [0, 0, 0]
]

k = 1
```

We can eliminate one obstacle and take this path:

```
(0,0) → (0,1) → (0,2)
                    ↓
(3,0) ← (2,0) ← (2,2) ← (1,2)
  ↓
(4,0) → (4,1) → (4,2)
```

However, the shortest path is:

```
(0,0) → (0,1) → (0,2)
                    ↓
                 (1,2)
                    ↓
                 (2,2)
                    ↓
                 (3,2)  // Eliminate this obstacle
                    ↓
                 (4,2)
```

Total steps = `6`.

**Output:&#x20;**`6`

## **1. Clarifying questions to ask the interviewer**

Before implementing the solution, clarify:

1. **Can we eliminate the starting or destination cell?**

   The constraints guarantee both are empty, so this is not an issue.
2. **Does eliminating an obstacle consume one unit of&#x20;**`k`**&#x20;permanently?**

   Yes. Each obstacle eliminated consumes one unit, and we cannot restore it.
3. **Can we revisit a previously visited cell?**

   Yes. We can revisit a cell if we arrive with a different remaining elimination budget. This is important for the BFS state representation.
4. **Can we move diagonally?**

   No. Only four directions are allowed.
5. **Does every move have the same cost?**

   Yes. Every move costs one step, so BFS is appropriate for finding the shortest path.
6. **Can&#x20;**`k`**&#x20;be larger than the number of obstacles?**

   Yes. In that case, we can effectively treat every obstacle as removable.

## **2. Core idea: BFS with state**

### **First, understand why ordinary BFS is insufficient**

In a normal shortest-path grid problem, our BFS queue stores:

```
(row, col, distance)
```

We maintain:

```
visited[row][col]
```

Once a cell is visited, we never need to visit it again because BFS guarantees that the first visit has the minimum distance.

But here, there is an additional constraint: the number of obstacles we can still eliminate.

Consider reaching the same cell through two different paths:

```
Path A:
Distance = 5
Remaining eliminations = 0

Path B:
Distance = 6
Remaining eliminations = 2
```

Which state is better?

Although Path A reaches the cell earlier, Path B has more elimination resources.

Path B might eventually produce a shorter valid path to the destination because it can pass through more obstacles.

Therefore, these are two different states:

```
(row, col, remainingK)
```

### **The correct BFS state**

Instead of storing just a position, store:

```
record State(int row, int col, int remainingK, int steps) {}
```

Each state tells us:

- `row`: Current row.
- `col`: Current column.
- `remainingK`: Number of obstacles we can still eliminate.
- `steps`: Number of steps taken to reach this state.

### **BFS exploration**

For every state:

1. Explore all four neighboring cells.
2. Ignore cells outside the grid.
3. If the neighboring cell is an obstacle, decrease `remainingK` by one.
4. If `remainingK` becomes negative, discard that path.
5. Otherwise, enqueue the new state.
6. The first time we reach the destination, return the number of steps.

Because BFS explores states in increasing order of distance, the first valid destination state gives the shortest path.

### **Visualizing the state space**

\#chatgpt-mermaid-\_r_9ca\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_9ca\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_9ca\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_9ca\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_9ca\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_9ca\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_9ca\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_9ca\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_9ca\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_9ca\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_9ca\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_9ca\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_9ca\_ p{margin:0;}#chatgpt-mermaid-\_r_9ca\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_9ca\_ .label text,#chatgpt-mermaid-\_r_9ca\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ .node rect,#chatgpt-mermaid-\_r_9ca\_ .node circle,#chatgpt-mermaid-\_r_9ca\_ .node ellipse,#chatgpt-mermaid-\_r_9ca\_ .node polygon,#chatgpt-mermaid-\_r_9ca\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .rough-node .label text,#chatgpt-mermaid-\_r_9ca\_ .node .label text,#chatgpt-mermaid-\_r_9ca\_ .image-shape .label,#chatgpt-mermaid-\_r_9ca\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_9ca\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .rough-node .label,#chatgpt-mermaid-\_r_9ca\_ .node .label,#chatgpt-mermaid-\_r_9ca\_ .image-shape .label,#chatgpt-mermaid-\_r_9ca\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_9ca\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_9ca\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_9ca\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_9ca\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_9ca\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_9ca\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_9ca\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_9ca\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_9ca\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_9ca\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_9ca\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_9ca\_ .icon-shape,#chatgpt-mermaid-\_r_9ca\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_9ca\_ .icon-shape p,#chatgpt-mermaid-\_r_9ca\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_9ca\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_9ca\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_9ca\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_9ca\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_9ca\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_9ca\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_9ca\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_9ca\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_9ca\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_9ca\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_9ca\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_9ca\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_9ca\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_9ca\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_9ca\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_9ca\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .node rect,#chatgpt-mermaid-\_r_9ca\_ .node circle,#chatgpt-mermaid-\_r_9ca\_ .node ellipse,#chatgpt-mermaid-\_r_9ca\_ .node polygon,#chatgpt-mermaid-\_r_9ca\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_9ca\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_9ca\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_9ca\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_9ca\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_9ca\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Start: (0,0,k)Explore four neighborsObstacle?Keep remainingKremainingK - 1remainingK = 0?Discard stateCheck visited stateEnqueue with steps + 1Destination?Return shortest stepsNoYesNoYesYesNo

## **3. Edge cases to watch out for**

| Edge case                          | Expected behavior                                  |
| ---------------------------------- | -------------------------------------------------- |
| `1 x 1` grid                       | Return `0` because start is destination            |
| `k = 0`                            | Can only travel through empty cells                |
| Destination unreachable            | Return `-1`                                        |
| Obstacles on every possible route  | Return `-1` if elimination budget is insufficient  |
| Multiple paths reach the same cell | Preserve different elimination budgets when useful |
| `k` is very large                  | We can take the Manhattan shortest path            |
| Grid with one row                  | Only left/right movement is possible               |
| Grid with one column               | Only up/down movement is possible                  |

One particularly important edge case:

```
0 1 0
0 0 0

k = 0
```

The top route is blocked, but the bottom route is valid.

Answer: `3`.

We must explore all four directions rather than greedily choosing the route with fewer immediate obstacles.

## **4. All approaches: Brute force to optimal**

### **Approach 1: Brute Force DFS (Backtracking)**

**Mental model:** Explore every possible simple path from the starting cell to the destination.

For each cell:

1. Try moving in all four directions.
2. If the next cell is an obstacle, consume one elimination.
3. If the elimination budget becomes negative, stop exploring that path.
4. Maintain the current path's visited cells to avoid cycles.
5. Whenever we reach the destination, update the minimum distance.
6. Backtrack and explore other possibilities.

Why do we need backtracking?

Suppose we visit a cell while exploring one path. That should not prevent another independent path from visiting it.

Therefore, we mark a cell before exploring it and unmark it afterward.

**Java 24 implementation:**

```java
class Solution {

    private static final int[][] DIRECTIONS = {
        {-1, 0}, // Up
        {1, 0},  // Down
        {0, -1}, // Left
        {0, 1}   // Right
    };

    private int minimumSteps;

    public int shortestPath(int[][] grid, int k) {

        int m = grid.length;
        int n = grid[0].length;

        // A 1x1 grid means we are already at the destination.
        if (m == 1 && n == 1) {
            return 0;
        }

        minimumSteps = Integer.MAX_VALUE;

        // We maintain the current recursion path's visited cells.
        // A cell can be visited again after backtracking.
        boolean[][] visited = new boolean[m][n];

        visited[0][0] = true;

        dfs(grid, 0, 0, k, 0, visited);

        // If no valid path was found, return -1.
        return minimumSteps == Integer.MAX_VALUE
                ? -1
                : minimumSteps;
    }

    private void dfs(
            int[][] grid,
            int row,
            int col,
            int remainingK,
            int steps,
            boolean[][] visited
    ) {

        int m = grid.length;
        int n = grid[0].length;

        // Every path reaching the destination is a valid candidate.
        // Update the global minimum.
        if (row == m - 1 && col == n - 1) {
            minimumSteps = Math.min(minimumSteps, steps);
            return;
        }

        // Any path that has already taken at least minimumSteps
        // cannot improve the answer because every additional move
        // increases the distance.
        if (steps >= minimumSteps) {
            return;
        }

        // Explore all four possible directions.
        for (int[] direction : DIRECTIONS) {

            int nextRow = row + direction[0];
            int nextCol = col + direction[1];

            // Ignore positions outside the grid.
            if (nextRow < 0 || nextRow >= m ||
                nextCol < 0 || nextCol >= n) {
                continue;
            }

            // Avoid cycles in the current path.
            if (visited[nextRow][nextCol]) {
                continue;
            }

            // Entering an obstacle consumes one elimination.
            int nextK = remainingK - grid[nextRow][nextCol];

            // We cannot use more eliminations than allowed.
            if (nextK < 0) {
                continue;
            }

            // Choose: mark this cell as visited.
            visited[nextRow][nextCol] = true;

            // Explore the new path.
            dfs(
                grid,
                nextRow,
                nextCol,
                nextK,
                steps + 1,
                visited
            );

            // Undo: restore the visited state so other paths
            // can independently explore this cell.
            visited[nextRow][nextCol] = false;
        }
    }
}

/*
 * TIME COMPLEXITY:
 *
 * O(4^(m*n)) upper bound.
 *
 * At every cell, we can potentially explore up to four directions.
 * Because visited cells cannot be repeated in the current path,
 * recursion explores simple paths rather than arbitrary cyclic paths.
 *
 * The actual number of simple paths can still be exponential.
 *
 * SPACE COMPLEXITY:
 *
 * O(m*n).
 *
 * visited[][] requires O(m*n) space.
 * The recursion stack can contain at most O(m*n) cells because
 * the current path cannot revisit a cell.
 *
 * WHY THIS IS NOT OPTIMAL:
 *
 * Many different paths can reach the same cell with the same
 * remaining elimination budget.
 *
 * DFS repeatedly explores these equivalent states.
 *
 * We need BFS and state tracking to avoid this repeated work
 * and guarantee that we find the shortest path efficiently.
 */
```

**Verdict:** Correct, but exponential. Not suitable for the given constraints.

### **Approach 2: BFS with 3D Visited Array (Optimal standard solution)**

This is the most straightforward optimal solution to explain in an interview.

#### **Why 3D visited?**

Our state consists of:

```
(row, col, remainingK)
```

Therefore, visited must also represent all three dimensions:

```java
boolean[][][] visited =
    new boolean[m][n][k + 1];
```

For example:

```
visited[2][3][0] = true
visited[2][3][1] = true
visited[2][3][2] = false
```

This means:

- We have visited `(2,3)` with zero eliminations remaining.
- We have visited `(2,3)` with one elimination remaining.
- We have not visited `(2,3)` with two eliminations remaining.

These are distinct states.

#### **Why does BFS guarantee the shortest path?**

BFS processes all states at distance `d` before processing any state at distance `d + 1`.

Since every move costs exactly one step, the first time we reach the destination, we have found the shortest valid path.

**Java 24 implementation:**

```java

import java.util.ArrayDeque;
import java.util.Queue;

class Solution {

    private static final int[][] DIRECTIONS = {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    // Each BFS state contains all information needed to continue
    // exploring a particular path.
    private record State(
        int row,
        int col,
        int remainingK,
        int steps
    ) {}

    public int shortestPath(int[][] grid, int k) {

        int m = grid.length;
        int n = grid[0].length;

        // We are already at the destination.
        if (m == 1 && n == 1) {
            return 0;
        }

        /*
         * OPTIMIZATION:
         *
         * The Manhattan shortest distance is:
         *
         * (m - 1) + (n - 1)
         *
         * Any Manhattan shortest path contains exactly that many
         * moves and enters at most m + n - 3 obstacle cells.
         *
         * Therefore, if k >= m + n - 3, we can eliminate every
         * possible obstacle along at least one Manhattan path.
         *
         * We can immediately return the theoretical minimum.
         */
        if (k >= m + n - 3) {
            return m + n - 2;
        }

        /*
         * visited[row][col][remainingK] indicates whether we have
         * already explored this exact state.
         *
         * We need three dimensions because reaching the same cell
         * with different remaining elimination budgets represents
         * different possibilities for future paths.
         */
        boolean[][][] visited =
            new boolean[m][n][k + 1];

        Queue<State> queue = new ArrayDeque<>();

        // Start at (0,0), with the complete elimination budget.
        queue.offer(new State(0, 0, k, 0));

        visited[0][0][k] = true;

        while (!queue.isEmpty()) {

            State current = queue.poll();

            int row = current.row();
            int col = current.col();
            int remainingK = current.remainingK();
            int steps = current.steps();

            // BFS guarantees that the first destination state
            // dequeued has the minimum number of steps.
            if (row == m - 1 && col == n - 1) {
                return steps;
            }

            // Explore all four neighboring cells.
            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                // Ignore positions outside the grid.
                if (nextRow < 0 || nextRow >= m ||
                    nextCol < 0 || nextCol >= n) {
                    continue;
                }

                /*
                 * If the next cell is empty:
                 *     remainingK stays unchanged.
                 *
                 * If it is an obstacle:
                 *     remainingK decreases by one.
                 */
                int nextK =
                    remainingK - grid[nextRow][nextCol];

                // This path requires more eliminations than available.
                if (nextK < 0) {
                    continue;
                }

                // Avoid exploring an identical state again.
                if (visited[nextRow][nextCol][nextK]) {
                    continue;
                }

                // Mark the complete state as visited.
                visited[nextRow][nextCol][nextK] = true;

                // Every transition represents exactly one move.
                queue.offer(
                    new State(
                        nextRow,
                        nextCol,
                        nextK,
                        steps + 1
                    )
                );
            }
        }

        // The queue is empty: no valid path reaches the destination.
        return -1;
    }
}

/*
 * TIME COMPLEXITY:
 *
 * O(m * n * k).
 *
 * Number of possible states:
 *
 *     m * n * (k + 1)
 *
 * Each state is enqueued at most once.
 *
 * For every state, we inspect exactly four possible directions.
 *
 * Therefore:
 *
 *     O(4 * m * n * (k + 1))
 *     = O(m * n * k)
 *
 * SPACE COMPLEXITY:
 *
 * O(m * n * k).
 *
 * visited[][][] stores up to m * n * (k + 1) boolean values.
 *
 * The BFS queue can also contain up to O(m * n * k) states.
 *
 * Total auxiliary space:
 *
 *     O(m * n * k)
 *
 * WHY THIS IS OPTIMAL FOR THE STANDARD APPROACH:
 *
 * BFS guarantees the shortest path because all edges have
 * equal weight.
 *
 * The 3D visited array ensures that each unique state is
 * explored only once.
 *
 * Given m,n <= 40 and k <= m*n, this state-space approach
 * is practical for the constraints.
 */

```

### **Approach 3: BFS with 2D Best Remaining Budget (Space-optimized)**

This is a more interesting interview optimization.

We have already established that the complete state is:

```
(row, col, remainingK)
```

But do we really need to store every possible `remainingK` in a 3D array?

No.

We can exploit a useful dominance property.

#### **Core intuition: More remaining eliminations is always better**

Suppose BFS reaches cell `(2,3)` through two paths:

```
Path A:
Steps = 5
Remaining k = 1

Path B:
Steps = 6
Remaining k = 0
```

Path B is strictly worse:

- It reaches the same cell later.
- It has fewer elimination resources.

There is no reason to explore Path B.

Path A can always simulate every future move available to Path B, while having one extra elimination.

So we can discard Path B.

Now consider:

```
Path A:
Steps = 5
Remaining k = 0

Path B:
Steps = 6
Remaining k = 2
```

We cannot discard Path B.

Although it arrives later, it has more resources and may be able to find a route that Path A cannot.

This gives us the dominance rule:

**If we have already reached a cell in fewer or equal steps with greater or equal remaining eliminations, the new state is useless.**

#### **Maintain only the maximum remaining budget**

We use:

```
int[][] bestRemainingK;
```

Meaning:

```
bestRemainingK[row][col]
    = Maximum remaining eliminations among
      previously explored states at this cell.
```

When a new state reaches `(row, col)`:

```java
if (nextK <= bestRemainingK[nextRow][nextCol]) {
    continue;
}
```

We discard it because BFS guarantees that previously processed states were reached in fewer or equal steps.

Otherwise:

```java
bestRemainingK[nextRow][nextCol] = nextK;
```

And enqueue it.

#### **Important: Why is this safe with BFS?**

BFS explores states in nondecreasing order of steps.

Therefore, when we encounter a state at a cell, any previously discovered state at that cell was reached in fewer or equal steps.

If the previously discovered state also has at least as much remaining budget, it dominates the new state.

The new state cannot produce a better solution.

**Java 24 implementation:**

```java

import java.util.ArrayDeque;
import java.util.Queue;

class Solution {

    private static final int[][] DIRECTIONS = {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    private record State(
        int row,
        int col,
        int remainingK,
        int steps
    ) {}

    public int shortestPath(int[][] grid, int k) {

        int m = grid.length;
        int n = grid[0].length;

        // Already at the destination.
        if (m == 1 && n == 1) {
            return 0;
        }

        // A Manhattan shortest path is possible if we can eliminate
        // every obstacle that could occur along such a path.
        if (k >= m + n - 3) {
            return m + n - 2;
        }

        /*
         * bestRemainingK[row][col] stores the maximum elimination
         * budget among states that have already been discovered
         * at this cell.
         *
         * -1 means that the cell has not been reached yet.
         *
         * We do not need a separate visited array for every k.
         */
        int[][] bestRemainingK = new int[m][n];

        for (int row = 0; row < m; row++) {
            java.util.Arrays.fill(bestRemainingK[row], -1);
        }

        Queue<State> queue = new ArrayDeque<>();

        // Initial state: starting cell, full budget, zero steps.
        queue.offer(new State(0, 0, k, 0));

        bestRemainingK[0][0] = k;

        while (!queue.isEmpty()) {

            State current = queue.poll();

            int row = current.row();
            int col = current.col();
            int remainingK = current.remainingK();
            int steps = current.steps();

            // First destination reached by BFS is optimal.
            if (row == m - 1 && col == n - 1) {
                return steps;
            }

            for (int[] direction : DIRECTIONS) {

                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                // Check grid boundaries.
                if (nextRow < 0 || nextRow >= m ||
                    nextCol < 0 || nextCol >= n) {
                    continue;
                }

                // Entering an obstacle consumes one elimination.
                int nextK =
                    remainingK - grid[nextRow][nextCol];

                // Cannot continue with a negative budget.
                if (nextK < 0) {
                    continue;
                }

                /*
                 * DOMINANCE CHECK:
                 *
                 * Suppose we have already discovered this cell
                 * with 2 eliminations remaining.
                 *
                 * Now another path reaches it with 1 elimination
                 * remaining.
                 *
                 * Because BFS processes paths in increasing distance,
                 * the previous path reached this cell in fewer or
                 * equal steps.
                 *
                 * It also has more resources.
                 *
                 * Therefore, the new state is dominated and can
                 * safely be discarded.
                 */
                if (nextK <= bestRemainingK[nextRow][nextCol]) {
                    continue;
                }

                /*
                 * This state is not dominated.
                 *
                 * Update the best known elimination budget.
                 */
                bestRemainingK[nextRow][nextCol] = nextK;

                // Explore the new state one step farther.
                queue.offer(
                    new State(
                        nextRow,
                        nextCol,
                        nextK,
                        steps + 1
                    )
                );
            }
        }

        // No valid path exists.
        return -1;
    }
}

/*
 * TIME COMPLEXITY:
 *
 * O(m * n * k).
 *
 * A cell can be enqueued with different remaining budgets.
 * However, bestRemainingK only allows a state when it improves
 * the maximum previously discovered budget at that cell.
 *
 * The remaining budget ranges from 0 to k.
 *
 * Therefore, each cell can have at most k + 1 improving states.
 *
 * Every state explores four directions.
 *
 * Total:
 *
 *     O(4 * m * n * (k + 1))
 *     = O(m * n * k)
 *
 * SPACE COMPLEXITY:
 *
 * O(m * n * k) WORST CASE for the queue.
 *
 * O(m * n) for bestRemainingK[][].
 *
 * IMPORTANT:
 *
 * Although the auxiliary dominance array uses only O(m*n) space,
 * the queue can still contain multiple states for a cell.
 *
 * Thus, the total worst-case auxiliary space remains O(m*n*k).
 *
 * PRACTICAL ADVANTAGE:
 *
 * The 3D approach explicitly stores every visited combination.
 *
 * This approach stores only the best remaining budget per cell
 * and prunes dominated states.
 *
 * It can significantly reduce the number of explored states
 * in practice.
 *
 * WHY BFS IS STILL CORRECT:
 *
 * The dominance optimization depends on BFS's level-order property.
 *
 * A previously discovered state always has a distance less than
 * or equal to the current state's distance.
 *
 * Without this guarantee, a state with a higher remaining budget
 * might have arrived much later and would not necessarily dominate
 * an earlier state.
 */

```

## **5. Compare all approaches**

| Approach           | Time complexity | Space complexity        | Correct? |
| ------------------ | --------------- | ----------------------- | -------- |
| DFS + Backtracking | Exponential     | O(m × n)                | Yes      |
| BFS + 3D visited   | O(m × n × k)    | O(m × n × k)            | Yes      |
| BFS + 2D dominance | O(m × n × k)    | O(m × n × k) worst case | Yes      |

### **Which approach should we use in an interview?**

My recommendation:

1. Start with DFS backtracking to establish the basic search idea.
2. Explain why DFS repeats work and does not naturally guarantee the shortest path.
3. Introduce BFS because every move has equal cost.
4. Explain why ordinary 2D visited is insufficient.
5. Implement BFS with 3D visited as the clean, easy-to-prove solution.
6. Discuss 2D dominance pruning as an optimization.

**The 3D BFS solution is my recommended interview submission.** It is straightforward, reliable, and comfortably satisfies the constraints.

The 2D dominance solution is a valuable follow-up optimization.

## **6. Interviewer follow-up questions and answers**

### **Q1. Why can't we use DFS to find the shortest path?**

DFS explores one path deeply before exploring other paths.

It does not explore paths in increasing order of distance.

We would need to explore all possible paths and maintain the minimum distance, which can be exponential.

BFS naturally finds the shortest path in an unweighted graph.

### **Q2. Why can't we use a simple&#x20;**`boolean[][] visited`**?**

Because reaching the same cell with different elimination budgets represents different states.

Example:

```
Cell: (2, 3)

State A: remainingK = 0
State B: remainingK = 2
```

State B has more options for future movement.

If we mark `(2,3)` visited when reaching it with zero eliminations, we might incorrectly prevent exploring it later with two eliminations.

Therefore, we need either:

- `boolean[][][] visited`, or
- `int[][] bestRemainingK` with dominance pruning.

### **Q3. Why is BFS better than Dijkstra here?**

Every movement costs exactly one step.

BFS is sufficient for an unweighted graph.

Dijkstra is useful when edges have different nonnegative weights.

Using Dijkstra here would introduce unnecessary complexity.

### **Q4. What happens if&#x20;**`k >= m + n - 3`**?**

We can immediately return:

```java
return m + n - 2;
```

Why?

The Manhattan shortest distance is:

\\[ (m-1)+(n-1)=m+n-2 \\]

A Manhattan shortest path visits exactly `m+n-1` cells, including the starting cell.

Since the starting cell is empty, at most `m+n-2` cells after the start could contain obstacles.

However, a tighter bound is `m+n-3`.

Why?

A Manhattan path has `m+n-2` moves. The final destination is guaranteed to be empty, so at most:

\\[ m+n-2-1=m+n-3 \\]

obstacles can be encountered.

Therefore, if `k` is at least this value, every Manhattan shortest path is feasible.

### **Q5. Can we use a 2D array to store the minimum steps instead?**

Not by itself.

Suppose we store:

```java
distance[row][col]
```

The first path reaches a cell in five steps with zero eliminations remaining.

A second path reaches it in six steps with three eliminations remaining.

The second path might be the only one that can successfully reach the destination.

Distance alone does not capture the available resources.

We need to account for both distance and remaining eliminations.

### **Q6. Can we store the minimum number of obstacles eliminated instead?**

Yes, but we must be careful about what we store and how we compare states.

For example:

```java
int[][] minimumObstaclesUsed;
```

This can support dominance pruning because fewer obstacles used means more resources remaining.

However, it must be combined with BFS's level-order guarantee.

Storing just the minimum obstacles used without considering the path distance is not sufficient in a general weighted or non-BFS search.

### **Q7. What if movements have different costs?**

Ordinary BFS is no longer sufficient.

We would generally use Dijkstra's algorithm.

The state would become:

```
(row, col, remainingK)
```

And the priority queue would order states by total accumulated cost.

### **Q8. Can we reconstruct the actual shortest path instead of just returning its length?**

Yes.

Maintain a parent reference for each discovered state.

For example:

```java
record State(
    int row,
    int col,
    int remainingK,
    int steps
) {}

record Parent(
    int row,
    int col,
    int remainingK
) {}
```

Store:

```
Map<State, Parent> parent;
```

Whenever we enqueue a new state, record the state from which it came.

Once we reach the destination:

1. Start from the destination state.
2. Follow parent references backward.
3. Stop at the starting state.
4. Reverse the collected path.

The additional space is proportional to the number of discovered states.

### **Q9. Why is the 2D dominance optimization safe?**

Suppose we have two states at the same cell:

```
A = (row, col, remainingK = 3, steps = 5)

B = (row, col, remainingK = 1, steps = 7)
```

A dominates B because:

- A arrives earlier.
- A has more remaining eliminations.
- Every continuation possible from B is also possible from A.

Therefore, exploring B cannot produce a better answer.

The important condition is that BFS guarantees A was reached no later than B.

### **Q10. What is the graph representation of this problem?**

Think of each combination of position and remaining elimination budget as a separate graph vertex.

```
(row, col, remainingK)
```

Each valid movement creates an edge to another state.

For example:

```
(0,0,2)
   |
   | Move right into an obstacle
   v
(0,1,1)
   |
   | Move down into an empty cell
   v
(1,1,1)
```

We are effectively running BFS on an expanded state-space graph.

This is a general technique used in many constrained shortest-path problems.

## **7. The most important mental model to remember**

This problem is not simply about finding the shortest path between two grid cells.

It is about finding the shortest path while managing a limited resource.

The resource is the number of obstacles we can eliminate.

Think of it this way:

```
Ordinary BFS:

(row, col)
    |
    v
Find shortest path


BFS with constraints:

(row, col, remainingResource)
    |
    v
Find shortest path while managing resources
```

This pattern appears in many other problems:

- Shortest path with a limited number of obstacle removals.
- Shortest path with a limited number of free passes.
- Shortest path with a limited number of special moves.
- Shortest path with a limited fuel budget.
- Shortest path with a limited number of state-changing operations.

### **Final interview takeaway**

Remember these three rules:

1. **Equal edge weights → BFS.**
2. **Additional constraints → Include them in the BFS state.**
3. **Dominated states → Prune them to optimize exploration.**

For LeetCode 1293, the key state is:

```
(row, col, remainingK)
```

And the recommended solution is **BFS with 3D visited**, with 2D dominance pruning as an optimization.

If you understand why the same cell can represent multiple different states, you've understood the most important concept behind this problem.
