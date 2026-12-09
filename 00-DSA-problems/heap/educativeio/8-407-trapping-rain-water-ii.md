# **407. Trapping Rain Water II — Hard**

**Pattern:** Greedy + Priority Queue (Min Heap) + BFS + Boundary Expansion

**Optimal Time Complexity:** \\(O(m \times n \times \log(m \times n))\\)

**Optimal Space Complexity:** \\(O(m \times n)\\)

## **0. Simplify the problem statement**

We are given a 2D matrix representing the height of terrain.

Each cell represents a block of a certain height.

When it rains:

- Water can accumulate in lower regions.
- Water cannot escape if it is surrounded by higher terrain.
- However, water can always escape through the boundary of the matrix.

Our task is to calculate the **total amount of water trapped across the entire matrix**.

### **Understand with an example**

```
heightMap = [
    [3, 3, 3, 3, 3],
    [3, 2, 2, 2, 3],
    [3, 2, 1, 2, 3],
    [3, 2, 2, 2, 3],
    [3, 3, 3, 3, 3]
]
```

Visualize the terrain:

```
3 3 3 3 3
3 2 2 2 3
3 2 1 2 3
3 2 2 2 3
3 3 3 3 3
```

The outer boundary has height 3.

Therefore:

- Cells with height 2 can hold 1 unit of water each.
- The center cell with height 1 can hold 2 units of water.

There are eight cells of height 2 and one cell of height 1.

Total trapped water:

\\[ 8 \times 1 + 1 \times 2 = 10 \\]

Answer = **10**

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

1. **Can water escape through any boundary cell?**

   Why: This determines where water can leak out. For this problem, yes.
2. **Can the matrix have only one row or one column?**

   Why: If there is no enclosed region, water cannot be trapped. Yes, these dimensions are allowed.
3. **Are heights always non-negative?**

   Why: This helps determine whether special handling for negative elevations is needed. Yes, heights are between 0 and 20,000.
4. **Can the matrix be modified?**

   Why: We may want to use a visited matrix or modify the input to mark processed cells. Prefer not to modify the input.
5. **What are the maximum dimensions?**

   Why: This determines whether brute-force approaches are feasible. Both dimensions can reach 200, so there can be 40,000 cells.

## **2. Core intuition — Think from the boundary inward**

This is the most important part of the problem.

In the 1D Trapping Rain Water problem, we calculate water based on the maximum height on the left and right.

In 2D, the situation is more complicated.

A cell can be surrounded by four directions, and water may escape through a path that is not directly adjacent to that cell.

**The key observation: Water level at a cell is determined by the minimum possible maximum height along a path from that cell to the boundary.**

Let's understand this.

### **Step 1: Why start from the boundary?**

Water can escape through the boundary.

Therefore, boundary cells cannot trap water.

We initially insert every boundary cell into a Min Heap.

Why a Min Heap?

We always want to process the cell with the smallest effective boundary height first.

This helps us discover the lowest escape boundary before exploring deeper cells.

### **Step 2: Expand inward**

Suppose we remove the smallest-height cell from the heap.

We examine its four neighbors:

```
        UP
         |
LEFT -- CELL -- RIGHT
         |
       DOWN
```

For every unvisited neighbor:

1. Mark it visited.
2. Calculate how much water it can trap.
3. Add its contribution to the answer.
4. Insert it into the heap with its effective height.

The effective height is:

\\[ \text{effectiveHeight} = \max(\text{currentBoundaryHeight}, \text{neighborHeight}) \\]

Why?

Imagine:

```
Current boundary height = 3
Neighbor terrain height = 1
```

The neighbor can hold:

\\[ 3 - 1 = 2 \\]

units of water.

But the neighbor's effective height becomes 3 because the water surface can reach height 3.

Now suppose:

```
Current boundary height = 3
Neighbor terrain height = 5
```

It cannot trap water because it is already taller than the current water boundary.

Its effective height becomes 5.

### **Step 3: Why use a Min Heap?**

Consider a cell surrounded by different possible escape routes.

We must discover the lowest possible escape boundary first.

If we process a higher boundary before a lower one, we might incorrectly assume that the cell can retain more water than it actually can.

The Min Heap guarantees that we always expand from the lowest currently discovered effective boundary.

### **Mental model**

Think of water filling a terrain from the outside inward.

- Start with the outer boundary.
- Find the lowest boundary cell.
- Explore its neighbors.
- Maintain the lowest possible water boundary.
- Continue until every cell has been processed.

This is essentially **Dijkstra-style boundary expansion**.

## **3. Visualize the algorithm**

\#chatgpt-mermaid-\_r_et8\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_et8\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_et8\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_et8\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_et8\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_et8\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_et8\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_et8\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_et8\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_et8\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_et8\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_et8\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_et8\_ p{margin:0;}#chatgpt-mermaid-\_r_et8\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_et8\_ .label text,#chatgpt-mermaid-\_r_et8\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ .node rect,#chatgpt-mermaid-\_r_et8\_ .node circle,#chatgpt-mermaid-\_r_et8\_ .node ellipse,#chatgpt-mermaid-\_r_et8\_ .node polygon,#chatgpt-mermaid-\_r_et8\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .rough-node .label text,#chatgpt-mermaid-\_r_et8\_ .node .label text,#chatgpt-mermaid-\_r_et8\_ .image-shape .label,#chatgpt-mermaid-\_r_et8\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_et8\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .rough-node .label,#chatgpt-mermaid-\_r_et8\_ .node .label,#chatgpt-mermaid-\_r_et8\_ .image-shape .label,#chatgpt-mermaid-\_r_et8\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_et8\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_et8\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_et8\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_et8\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_et8\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_et8\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_et8\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_et8\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_et8\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_et8\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_et8\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_et8\_ .icon-shape,#chatgpt-mermaid-\_r_et8\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_et8\_ .icon-shape p,#chatgpt-mermaid-\_r_et8\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_et8\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_et8\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_et8\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_et8\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_et8\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_et8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_et8\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_et8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_et8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_et8\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_et8\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_et8\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_et8\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_et8\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_et8\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_et8\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .node rect,#chatgpt-mermaid-\_r_et8\_ .node circle,#chatgpt-mermaid-\_r_et8\_ .node ellipse,#chatgpt-mermaid-\_r_et8\_ .node polygon,#chatgpt-mermaid-\_r_et8\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_et8\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_et8\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_et8\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_et8\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_et8\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}Initialize Min HeapInsert all boundary cellsMark boundary cells visitedHeap empty?Remove minimum height cellExplore four neighborsNeighbor visited?Mark neighbor visitedCalculate trapped waterUpdate effective heightInsert neighbor into MinHeapReturn total trapped waterNoYesNoYes

# **4. All possible solutions**

## **Approach 1: Brute Force — Find the minimum escape boundary for every cell**

### **Intuition**

For each cell, we want to determine the minimum possible maximum height along any path from that cell to the boundary.

Mathematically:

\\[ waterLevel(i,j) = \min\_{P \in Paths(i,j,boundary)} \max\_{(r,c)\in P} heightMap[r][c] \\]

Then:

\\[ water(i,j) = waterLevel(i,j) - heightMap[i][j] \\]

If we independently search all possible paths for every cell, the number of paths can become exponential.

A straightforward brute-force path enumeration is therefore impractical.

We can instead use a repeated relaxation algorithm (Bellman-Ford-like approach), which is still much slower than the heap solution.

### **Java 24 — Repeated relaxation**

```java
class SolutionBruteForce {

    private static final int INF = Integer.MAX_VALUE;

    private static final int[][] DIRECTIONS = {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    public int trapRainWater(int[][] heightMap) {

        int m = heightMap.length;
        int n = heightMap[0].length;

        // waterLevel[i][j] stores the minimum possible maximum
        // elevation required to reach the boundary from this cell.
        //
        // Initially, every cell is unreachable (INF).
        int[][] waterLevel = new int[m][n];

        for (int[] row : waterLevel) {
            Arrays.fill(row, INF);
        }

        // Boundary cells can directly reach the outside.
        // Therefore, their minimum escape level is their own height.
        for (int i = 0; i < m; i++) {
            waterLevel[i][0] = heightMap[i][0];
            waterLevel[i][n - 1] = heightMap[i][n - 1];
        }

        for (int j = 0; j < n; j++) {
            waterLevel[0][j] = heightMap[0][j];
            waterLevel[m - 1][j] = heightMap[m - 1][j];
        }

        // Repeatedly relax all cells until no better escape
        // level can be discovered.
        //
        // Transition:
        // candidate = max(current escape level, neighbor height)
        //
        // We minimize this candidate because we want the
        // lowest possible escape boundary.
        boolean changed;

        do {

            changed = false;

            for (int i = 0; i < m; i++) {

                for (int j = 0; j < n; j++) {

                    for (int[] dir : DIRECTIONS) {

                        int nr = i + dir[0];
                        int nc = j + dir[1];

                        if (nr < 0 || nr >= m ||
                            nc < 0 || nc >= n) {
                            continue;
                        }

                        int candidate = Math.max(
                            waterLevel[nr][nc],
                            heightMap[i][j]
                        );

                        if (candidate < waterLevel[i][j]) {

                            waterLevel[i][j] = candidate;
                            changed = true;
                        }
                    }
                }
            }

        } while (changed);

        // Sum the difference between the minimum escape level
        // and the actual terrain height.
        //
        // Boundary cells naturally contribute zero.
        int totalWater = 0;

        for (int i = 0; i < m; i++) {

            for (int j = 0; j < n; j++) {

                totalWater += waterLevel[i][j] - heightMap[i][j];
            }
        }

        return totalWater;
    }
}
```

**Complexity:**

- Time: \\(O(V^2)\\) in the worst case for this repeated relaxation implementation, where \\(V=m \times n\\).
- Space: \\(O(V)\\).

This is useful for understanding the mathematical problem but is not suitable for the given constraints.

## **Approach 2: Optimal — Boundary BFS using Min Heap**

This is the standard and optimal solution.

### **Important observation**

We do not need to repeatedly calculate escape boundaries.

Instead, we process cells in increasing order of their effective boundary heights.

The Min Heap gives us this ordering automatically.

### **Java 24 — Optimal solution**

```java

import java.util.PriorityQueue;

class Solution {

    // Represents a cell in the 2D height map.
    //
    // row and col identify the cell.
    // height represents its effective boundary height,
    // NOT necessarily its original terrain height.
    private record Cell(int row, int col, int height) {}

    private static final int[][] DIRECTIONS = {
        {-1, 0},  // Up
        {1, 0},   // Down
        {0, -1},  // Left
        {0, 1}    // Right
    };

    public int trapRainWater(int[][] heightMap) {

        int m = heightMap.length;
        int n = heightMap[0].length;

        // --------------------------------------------------
        // EDGE CASE:
        // A matrix with fewer than 3 rows or columns cannot
        // contain an enclosed interior region.
        // Therefore, no water can be trapped.
        // --------------------------------------------------
        if (m < 3 || n < 3) {
            return 0;
        }

        // Min Heap:
        // Always processes the cell having the smallest
        // effective boundary height first.
        //
        // This is essential because we must discover the
        // lowest possible escape boundary before exploring
        // cells behind it.
        PriorityQueue<Cell> minHeap =
            new PriorityQueue<>(
                (a, b) -> Integer.compare(a.height(), b.height())
            );

        // visited[r][c] ensures that each cell is inserted
        // into the heap and processed at most once.
        boolean[][] visited = new boolean[m][n];

        // --------------------------------------------------
        // STEP 1: INSERT ALL BOUNDARY CELLS
        // --------------------------------------------------
        //
        // Boundary cells cannot trap water because water
        // can escape directly from them.
        //
        // Insert the top and bottom boundaries.
        for (int j = 0; j < n; j++) {

            minHeap.offer(new Cell(0, j, heightMap[0][j]));
            minHeap.offer(new Cell(m - 1, j, heightMap[m - 1][j]));

            visited[0][j] = true;
            visited[m - 1][j] = true;
        }

        // Insert the left and right boundaries.
        //
        // Start from row 1 and stop before the last row
        // to avoid inserting the four corners twice.
        for (int i = 1; i < m - 1; i++) {

            minHeap.offer(new Cell(i, 0, heightMap[i][0]));
            minHeap.offer(new Cell(i, n - 1, heightMap[i][n - 1]));

            visited[i][0] = true;
            visited[i][n - 1] = true;
        }

        // Accumulates the total trapped water.
        int totalWater = 0;

        // --------------------------------------------------
        // STEP 2: EXPAND FROM THE BOUNDARY INWARD
        // --------------------------------------------------
        while (!minHeap.isEmpty()) {

            // Always remove the cell with the smallest
            // effective boundary height.
            Cell current = minHeap.poll();

            int row = current.row();
            int col = current.col();
            int boundaryHeight = current.height();

            // --------------------------------------------------
            // STEP 3: EXPLORE FOUR NEIGHBORS
            // --------------------------------------------------
            for (int[] dir : DIRECTIONS) {

                int nr = row + dir[0];
                int nc = col + dir[1];

                // Ignore cells outside the matrix.
                if (nr < 0 || nr >= m ||
                    nc < 0 || nc >= n) {
                    continue;
                }

                // A cell is processed only once.
                if (visited[nr][nc]) {
                    continue;
                }

                // Mark visited when inserting into the heap,
                // not when removing it.
                //
                // Why?
                // The first time a cell is discovered, it is
                // through the lowest available effective
                // boundary. Dijkstra's greedy property ensures
                // that this gives its optimal escape level.
                visited[nr][nc] = true;

                int neighborHeight = heightMap[nr][nc];

                // --------------------------------------------------
                // STEP 4: CALCULATE TRAPPED WATER
                // --------------------------------------------------
                //
                // If the current boundary is taller than the
                // neighboring terrain, water can accumulate.
                //
                // Water amount:
                // max(0, boundaryHeight - neighborHeight)
                //
                // Example:
                // boundaryHeight = 3
                // neighborHeight = 1
                // trapped water = 2
                totalWater += Math.max(
                    0,
                    boundaryHeight - neighborHeight
                );

                // --------------------------------------------------
                // STEP 5: UPDATE EFFECTIVE BOUNDARY HEIGHT
                // --------------------------------------------------
                //
                // The neighbor's effective height becomes:
                //
                // max(current boundary height, original height)
                //
                // Why?
                // If the neighbor is lower, it fills with water
                // up to the current boundary height.
                //
                // If the neighbor is higher, it cannot be
                // submerged, so its own height becomes the
                // effective boundary.
                int effectiveHeight = Math.max(
                    boundaryHeight,
                    neighborHeight
                );

                // Add the discovered cell to the Min Heap.
                //
                // Future expansion from this cell will use
                // its effective boundary height.
                minHeap.offer(
                    new Cell(nr, nc, effectiveHeight)
                );
            }
        }

        // Every interior cell has been processed exactly once.
        return totalWater;
    }
}

```

## **5. Dry run of the optimal approach**

Consider Example 2:

```
3 3 3 3 3
3 2 2 2 3
3 2 1 2 3
3 2 2 2 3
3 3 3 3 3
```

### **Step 1: Initialize the Min Heap**

Insert every boundary cell.

All boundary cells have height 3.

The heap initially contains:

```
(0,0,3)
(0,1,3)
(0,2,3)
...
(4,4,3)
```

All boundary cells are marked visited.

### **Step 2: Process boundary cells**

Remove a cell with height 3.

Explore its neighbors.

For example:

```
Current boundary height = 3

Neighbor height = 2
```

Water trapped:

\\[ 3-2=1 \\]

Effective height:

\\[ \max(3,2)=3 \\]

Insert this neighbor into the heap with effective height 3.

### **Step 3: Process the center**

Eventually, we reach the center cell.

```
Neighbor terrain height = 1
Effective boundary height = 3
```

Water trapped:

\\[ 3-1=2 \\]

Its effective height becomes:

\\[ \max(3,1)=3 \\]

### **Step 4: Final calculation**

```
3 3 3 3 3
3 1 1 1 3
3 1 2 1 3
3 1 1 1 3
3 3 3 3 3
```

The numbers inside the matrix represent water trapped at each cell.

```
0 0 0 0 0
0 1 1 1 0
0 1 2 1 0
0 1 1 1 0
0 0 0 0 0
```

Total:

\\[ 8(1)+1(2)=10 \\]

Answer: **10**

## **6. Edge cases to watch out for**

| Edge case                           | Expected behavior                     |
| ----------------------------------- | ------------------------------------- |
| Single row                          | Return 0                              |
| Single column                       | Return 0                              |
| 2 × 2 matrix                        | Return 0                              |
| All cells have equal height         | Return 0                              |
| Interior cells higher than boundary | Return 0 for those cells              |
| Interior cells lower than boundary  | Trap water                            |
| Multiple possible escape paths      | Use the minimum effective boundary    |
| Heights are zero                    | Handle normally                       |
| Large dimensions (200 × 200)        | Min Heap solution handles efficiently |

### **Important implementation mistakes**

**1. Forgetting to insert all boundary cells**

If we start from only one boundary, we may miss lower escape routes.

**2. Using the original neighbor height in the heap**

Incorrect:

```
minHeap.offer(new Cell(nr, nc, neighborHeight));
```

Correct:

```
minHeap.offer(
    new Cell(nr, nc, Math.max(boundaryHeight, neighborHeight))
);
```

This is the most important detail.

**3. Marking visited when polling instead of inserting**

Marking visited at insertion prevents duplicate heap entries and ensures each cell is processed once.

**4. Using a normal Queue instead of a PriorityQueue**

A normal BFS processes cells in insertion order, not in increasing effective boundary height.

We need a Min Heap to preserve the greedy ordering.

## **7. Complexity analysis**

Let:

\\[ V=m \times n \\]

Each cell is inserted into the Min Heap at most once.

Each cell examines at most four neighbors.

| Operation                 | Complexity              |
| ------------------------- | ----------------------- |
| Initialize boundary cells | \\(O(m+n)\\)            |
| Heap insertion            | \\(O(\log V)\\)         |
| Heap removal              | \\(O(\log V)\\)         |
| Explore neighbors         | \\(O(1)\\) per neighbor |
| Process all cells         | \\(O(V)\\)              |

### **Time complexity**

There are at most \\(V\\) heap insertions and \\(V\\) heap removals.

Each operation costs \\(O(\log V)\\).

Therefore:

\\[ \boxed{O(m \times n \times \log(m \times n))} \\]

### **Space complexity**

We maintain:

- Min Heap containing up to \\(O(m \times n)\\) cells.
- Visited matrix containing \\(O(m \times n)\\) entries.
- Four direction vectors, which require \\(O(1)\\) space.

Therefore:

\\[ \boxed{O(m \times n)} \\]

For maximum constraints:

\\[ m=n=200 \\]

\\[ V=40,000 \\]

The heap-based approach is efficient enough.

# **8. Interviewer follow-up questions**

### **Q1. Why can't we solve this using the standard 1D Trapping Rain Water two-pointer approach?**

**Answer:**

In 1D, water level depends on the maximum height to the left and right.

In 2D, water can escape through multiple possible paths involving four directions.

A cell's water level depends on the minimum possible maximum elevation along any path to the boundary.

Therefore, the 1D two-pointer approach cannot be directly extended.

### **Q2. Why do we use a Min Heap instead of a Max Heap?**

**Answer:**

We need to process the lowest effective boundary first.

A lower boundary represents a potential escape route that can limit the amount of water retained.

A Max Heap would prioritize higher boundaries and could incorrectly calculate trapped water.

### **Q3. Why do we use&#x20;**`Math.max()`**&#x20;when calculating effective height?**

**Answer:**

Suppose:

```
Current boundary = 5
Neighbor terrain = 2
```

The neighbor fills with water up to 5.

Its effective height becomes 5.

But if:

```
Current boundary = 5
Neighbor terrain = 7
```

The neighbor itself is already higher than the boundary.

Its effective height must become 7.

Therefore:

```
Math.max(currentBoundary, neighborHeight)
```

### **Q4. Why is marking visited during insertion safe?**

**Answer:**

This is similar to Dijkstra's algorithm.

The heap processes cells in increasing order of their effective escape heights.

When a cell is first discovered, its effective height is optimal because any alternative route with a lower effective height would have been processed earlier.

Therefore, we don't need to insert that cell again.

### **Q5. Can we solve this using Dijkstra's algorithm?**

**Answer:**

Yes!

This problem can be viewed as a modified Dijkstra shortest-path problem.

For each cell:

- Its neighbors are the adjacent cells.
- The transition cost is the maximum of the current path cost and the neighbor's elevation.
- We minimize the maximum elevation encountered along the path.

The relaxation formula is:

\\[ dist[v]=\min(dist[v],\max(dist[u],height[v])) \\]

This is a minimax version of Dijkstra's algorithm.

### **Q6. What is the difference between Trapping Rain Water I and II?**

| Feature              | Rain Water I          | Rain Water II           |
| -------------------- | --------------------- | ----------------------- |
| Input                | 1D array              | 2D matrix               |
| Main technique       | Two pointers          | Min Heap + BFS          |
| Boundary information | Left and right maxima | Minimum escape boundary |
| Time complexity      | \\(O(n)\\)            | \\(O(mn\log(mn))\\)     |
| Space complexity     | \\(O(1)\\)            | \\(O(mn)\\)             |

### **Q7. Can we optimize the space complexity to O(1)?**

**Answer:**

Not while maintaining this standard heap-based approach.

We need to maintain both:

- The cells waiting to be processed.
- Which cells have already been visited.

Both can require \\(O(mn)\\) space.

Removing the visited matrix by modifying the input is possible, but the heap still requires \\(O(mn)\\) space in the worst case.

## **9. Final interview takeaway**

Remember these three things:

1. **Start from the boundary**, because water escapes through the boundary.
2. **Use a Min Heap**, because we must always process the lowest effective boundary first.
3. **Update effective height using&#x20;**`Math.max()`, because a low cell fills up to the current boundary height.

The most important formula is:

\\[ \boxed{ water=\max(0,boundaryHeight-neighborHeight) } \\]

And:

\\[ \boxed{ newBoundaryHeight=\max(boundaryHeight,neighborHeight) } \\]

**Pattern to remember:** Whenever a problem involves expanding from multiple boundary sources while always processing the minimum cost or height first, think of **Multi-source Dijkstra using a Min Heap**.

