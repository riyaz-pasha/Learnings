import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

class Matrix01 {

    record Entry(int row, int col, int distance) {
    }

    private static final int[][] DIRECTIONS = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

    public int[][] updateMatrix(int[][] mat) {
        int rows = mat.length;
        int cols = mat[0].length;
        Queue<Entry> queue = new LinkedList<>();
        boolean[][] visited = new boolean[rows][cols];

        // 1️⃣ Initialize queue with all 0s
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (mat[r][c] == 0) {
                    queue.offer(new Entry(r, c, 0));
                    visited[r][c] = true;
                }
            }
        }

        // 2️⃣ BFS to find shortest distance to 0
        while (!queue.isEmpty()) {
            Entry entry = queue.poll();
            int row = entry.row(), col = entry.col(), dist = entry.distance();

            for (int[] dir : DIRECTIONS) {
                int nr = row + dir[0];
                int nc = col + dir[1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !visited[nr][nc]) {
                    visited[nr][nc] = true;
                    mat[nr][nc] = dist + 1;
                    queue.offer(new Entry(nr, nc, dist + 1));
                }
            }
        }

        return mat;
    }
}

class Solution {

    private record Cell(int row, int col) {
    }

    // 4 directions: up, down, left, right
    private static final int[][] DIRECTIONS = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

    public int[][] updateMatrix(int[][] mat) {
        int m = mat.length;
        int n = mat[0].length;

        int[][] distance = new int[m][n];
        boolean[][] visited = new boolean[m][n];
        Queue<Cell> queue = new LinkedList<>();

        // Step 1: Add all 0 cells to queue and mark as visited
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {
                    queue.offer(new Cell(i, j));
                    visited[i][j] = true;
                    distance[i][j] = 0;
                }
            }
        }

        // Step 2: Multi-source BFS from all 0 cells
        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            // Explore all 4 neighbors
            for (int[] dir : DIRECTIONS) {
                int newRow = current.row() + dir[0];
                int newCol = current.col() + dir[1];

                // Check bounds and if not visited
                if (isValid(newRow, newCol, m, n) && !visited[newRow][newCol]) {
                    visited[newRow][newCol] = true;
                    distance[newRow][newCol] = distance[current.row()][current.col()] + 1;
                    queue.offer(new Cell(newRow, newCol));
                }
            }
        }

        return distance;
    }

    private boolean isValid(int row, int col, int m, int n) {
        return row >= 0 && row < m && col >= 0 && col < n;
    }
}










































class MatrixAllSolutions {

    // =================================================================
    // APPROACH 1: BRUTE FORCE - BFS from each cell
    // Time: O(m*n * m*n) = O((m*n)^2)
    // Space: O(m*n) for queue
    // =================================================================

    public int[][] updateMatrixBruteForce(int[][] mat) {
        int m = mat.length;
        int n = mat[0].length;
        int[][] result = new int[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {
                    result[i][j] = 0;
                } else {
                    result[i][j] = bfsFromCell(mat, i, j);
                }
            }
        }
        return result;
    }

    private int bfsFromCell(int[][] mat, int startRow, int startCol) {
        int m = mat.length;
        int n = mat[0].length;
        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[m][n];
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        queue.offer(new int[] { startRow, startCol, 0 });
        visited[startRow][startCol] = true;

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int row = curr[0], col = curr[1], dist = curr[2];

            if (mat[row][col] == 0) {
                return dist;
            }

            for (int[] dir : dirs) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (newRow >= 0 && newRow < m && newCol >= 0 && newCol < n
                        && !visited[newRow][newCol]) {
                    visited[newRow][newCol] = true;
                    queue.offer(new int[] { newRow, newCol, dist + 1 });
                }
            }
        }
        return -1; // Should never reach here
    }

    // =================================================================
    // APPROACH 2: MULTI-SOURCE BFS (OPTIMAL)
    // Time: O(m*n)
    // Space: O(m*n)
    // =================================================================

    public int[][] updateMatrixMultiSourceBFS(int[][] mat) {
        int m = mat.length;
        int n = mat[0].length;
        int[][] distance = new int[m][n];
        boolean[][] visited = new boolean[m][n];
        Queue<int[]> queue = new LinkedList<>();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        // Add all 0 cells to queue
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {
                    queue.offer(new int[] { i, j });
                    visited[i][j] = true;
                }
            }
        }

        // BFS from all 0s simultaneously
        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int row = curr[0], col = curr[1];

            for (int[] dir : dirs) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (newRow >= 0 && newRow < m && newCol >= 0 && newCol < n
                        && !visited[newRow][newCol]) {
                    visited[newRow][newCol] = true;
                    distance[newRow][newCol] = distance[row][col] + 1;
                    queue.offer(new int[] { newRow, newCol });
                }
            }
        }

        return distance;
    }

    // =================================================================
    // APPROACH 3: MULTI-SOURCE BFS (Space Optimized - No visited array)
    // Time: O(m*n)
    // Space: O(m*n) for queue only
    // =================================================================

    public int[][] updateMatrixBFSOptimized(int[][] mat) {
        int m = mat.length;
        int n = mat[0].length;
        int[][] distance = new int[m][n];
        Queue<int[]> queue = new LinkedList<>();
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        // Initialize: 0 for zeros, MAX_VALUE for ones
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {
                    queue.offer(new int[] { i, j });
                    distance[i][j] = 0;
                } else {
                    distance[i][j] = Integer.MAX_VALUE;
                }
            }
        }

        // BFS
        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int row = curr[0], col = curr[1];

            for (int[] dir : dirs) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (newRow >= 0 && newRow < m && newCol >= 0 && newCol < n) {
                    // Only process if we found a shorter distance
                    if (distance[newRow][newCol] > distance[row][col] + 1) {
                        distance[newRow][newCol] = distance[row][col] + 1;
                        queue.offer(new int[] { newRow, newCol });
                    }
                }
            }
        }

        return distance;
    }

    // =================================================================
    // APPROACH 4: DYNAMIC PROGRAMMING (Two-Pass)
    // Time: O(m*n)
    // Space: O(1) if we modify input, O(m*n) otherwise
    // =================================================================

    public int[][] updateMatrixDP(int[][] mat) {
        int m = mat.length;
        int n = mat[0].length;
        int[][] dp = new int[m][n];
        int MAX = m + n; // Maximum possible distance in grid

        // Initialize
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                dp[i][j] = (mat[i][j] == 0) ? 0 : MAX;
            }
        }

        // Pass 1: Top-left to bottom-right (check top and left)
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (dp[i][j] > 0) {
                    if (i > 0) {
                        dp[i][j] = Math.min(dp[i][j], dp[i - 1][j] + 1);
                    }
                    if (j > 0) {
                        dp[i][j] = Math.min(dp[i][j], dp[i][j - 1] + 1);
                    }
                }
            }
        }

        // Pass 2: Bottom-right to top-left (check bottom and right)
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (dp[i][j] > 0) {
                    if (i < m - 1) {
                        dp[i][j] = Math.min(dp[i][j], dp[i + 1][j] + 1);
                    }
                    if (j < n - 1) {
                        dp[i][j] = Math.min(dp[i][j], dp[i][j + 1] + 1);
                    }
                }
            }
        }

        return dp;
    }

    // =================================================================
    // APPROACH 5: DFS with Memoization (NOT RECOMMENDED - can be slow)
    // Time: O(m*n) best case, O((m*n)^2) worst case
    // Space: O(m*n) for memoization + O(m*n) recursion stack
    // =================================================================

    public int[][] updateMatrixDFS(int[][] mat) {
        int m = mat.length;
        int n = mat[0].length;
        int[][] memo = new int[m][n];

        for (int i = 0; i < m; i++) {
            Arrays.fill(memo[i], -1);
        }

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                dfs(mat, memo, i, j);
            }
        }

        return memo;
    }

    private int dfs(int[][] mat, int[][] memo, int i, int j) {
        int m = mat.length;
        int n = mat[0].length;

        if (i < 0 || i >= m || j < 0 || j >= n) {
            return Integer.MAX_VALUE - 1; // Avoid overflow
        }

        if (mat[i][j] == 0) {
            return 0;
        }

        if (memo[i][j] != -1) {
            return memo[i][j];
        }

        // Try all 4 directions
        int up = dfs(mat, memo, i - 1, j);
        int down = dfs(mat, memo, i + 1, j);
        int left = dfs(mat, memo, i, j - 1);
        int right = dfs(mat, memo, i, j + 1);

        memo[i][j] = Math.min(Math.min(up, down), Math.min(left, right)) + 1;
        return memo[i][j];
    }

    // =================================================================
    // TEST HELPER
    // =================================================================

    public static void main(String[] args) {
        MatrixAllSolutions sol = new MatrixAllSolutions();

        int[][] mat = {
                { 0, 0, 0 },
                { 0, 1, 0 },
                { 1, 1, 1 }
        };

        System.out.println("Input:");
        printMatrix(mat);

        System.out.println("\nApproach 1 - Brute Force:");
        printMatrix(sol.updateMatrixBruteForce(mat));

        System.out.println("\nApproach 2 - Multi-Source BFS:");
        printMatrix(sol.updateMatrixMultiSourceBFS(mat));

        System.out.println("\nApproach 3 - BFS Optimized:");
        printMatrix(sol.updateMatrixBFSOptimized(mat));

        System.out.println("\nApproach 4 - Dynamic Programming:");
        printMatrix(sol.updateMatrixDP(mat));

        System.out.println("\nApproach 5 - DFS with Memoization:");
        printMatrix(sol.updateMatrixDFS(mat));
    }

    private static void printMatrix(int[][] mat) {
        for (int[] row : mat) {
            System.out.println(Arrays.toString(row));
        }
    }
}






































































import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/*
 * ============================================================================
 * 542. 01 MATRIX
 * ============================================================================
 *
 * Problem:
 *
 * Given an m x n binary matrix mat, return a matrix where each cell contains
 * the distance to the nearest cell containing 0.
 *
 * Distance is calculated using 4-directional movement:
 *
 *     Up
 *     Down
 *     Left
 *     Right
 *
 * Each movement has a cost of 1.
 *
 *
 * Example:
 *
 * Input:
 *
 *     0  0  0
 *     0  1  0
 *     1  1  1
 *
 * Output:
 *
 *     0  0  0
 *     0  1  0
 *     1  2  1
 *
 *
 * IMPORTANT OBSERVATIONS:
 *
 * 1. Every cell containing 0 is a source.
 *
 * 2. Every cell containing 1 needs to find its shortest distance to
 *    the nearest source (cell containing 0).
 *
 * 3. This is an unweighted shortest-path problem on a grid.
 *
 * 4. We can model the grid as an undirected graph:
 *
 *       - Every cell represents a vertex.
 *       - Every valid 4-directional connection represents an edge.
 *       - Every edge has a weight of 1.
 *
 * 5. We need the shortest distance from every vertex to its nearest
 *    source vertex (a cell containing 0).
 *
 *
 * AVAILABLE APPROACHES:
 *
 * 1. Brute Force: Run BFS independently from every cell.
 * 2. Multi-source BFS with an explicit visited array.
 * 3. Multi-source BFS using the distance matrix as visited.
 * 4. Dynamic Programming using two directional passes.
 * 5. DFS with naive memoization: NOT A VALID GENERAL SOLUTION.
 *
 *
 * The first four approaches are implemented below.
 *
 * The fifth approach is explained at the end because the original
 * DFS + memoization implementation has a correctness problem.
 *
 *
 * ASSUMPTION:
 *
 * The input is a rectangular binary matrix.
 *
 * The original problem guarantees at least one zero.
 * These implementations also handle the no-zero case by returning -1
 * for cells whose nearest zero does not exist.
 */

class MatrixAllSolutions {

    // Four possible movement directions.
    private static final int[][] DIRECTIONS = {
            { -1, 0 },  // Up
            { 1, 0 },   // Down
            { 0, -1 },  // Left
            { 0, 1 }    // Right
    };

    /*
     * Represents a cell's coordinates.
     *
     * Java record automatically provides:
     * - Constructor
     * - Accessors
     * - equals()
     * - hashCode()
     * - toString()
     */
    private record Cell(int row, int col) {
    }

    /*
     * Represents a cell and the distance from the BFS starting cell.
     *
     * Used by the brute-force BFS approach.
     */
    private record CellWithDistance(int row, int col, int distance) {
    }


    // =========================================================================
    // APPROACH 1: BRUTE FORCE - BFS FROM EVERY CELL
    // =========================================================================
    //
    // INTUITION:
    //
    // For every cell containing 1:
    //
    // 1. Start an independent BFS from that cell.
    // 2. Explore neighboring cells level by level.
    // 3. Stop as soon as we encounter a cell containing 0.
    // 4. The current BFS distance is the answer for that starting cell.
    //
    // Why can we stop at the first zero?
    //
    // BFS explores cells in increasing order of distance:
    //
    //     Level 0 -> Starting cell.
    //     Level 1 -> Cells at distance 1.
    //     Level 2 -> Cells at distance 2.
    //     Level 3 -> Cells at distance 3.
    //     ...
    //
    // Therefore, the first zero encountered is guaranteed to be
    // the nearest zero.
    //
    //
    // ALGORITHM:
    //
    // For every cell:
    //
    //     If mat[row][col] == 0:
    //         answer[row][col] = 0
    //
    //     Otherwise:
    //         answer[row][col] = BFS from this cell to the nearest zero.
    //
    //
    // COMPLEXITY:
    //
    // Let:
    //     m = number of rows.
    //     n = number of columns.
    //     N = m * n = total number of cells.
    //
    // TIME COMPLEXITY:
    //
    // Outer loops visit all N cells.
    //
    // For every cell containing 1:
    //     BFS can potentially visit all N cells.
    //
    // Therefore:
    //
    //     O(N * N)
    //     O((m * n)^2)
    //
    // SPACE COMPLEXITY:
    //
    // Each BFS creates:
    //     1. A visited[][] array of size m * n.
    //     2. A queue that can contain O(m * n) cells.
    //
    // Therefore:
    //
    //     O(m * n) auxiliary space.
    //
    // Additionally, the returned result matrix takes O(m * n) space.
    //
    // This approach is inefficient because we repeatedly explore
    // the same cells from different starting positions.


    public int[][] updateMatrixBruteForce(int[][] mat) {

        if (mat == null || mat.length == 0 || mat[0].length == 0) {
            return mat;
        }

        int rows = mat.length;
        int cols = mat[0].length;

        // Stores the shortest distance to the nearest zero for every cell.
        int[][] distance = new int[rows][cols];

        /*
         * Visit every cell.
         *
         * For every cell containing 1, run an independent BFS.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                // A zero is already at distance 0 from itself.
                if (mat[row][col] == 0) {

                    distance[row][col] = 0;

                } else {

                    // Find the nearest zero using BFS from this cell.
                    distance[row][col] = bfsFromCell(mat, row, col);
                }
            }
        }

        return distance;
    }


    /*
     * Performs BFS starting from (startRow, startCol).
     *
     * Returns the minimum distance to any cell containing 0.
     *
     * Returns -1 if there is no zero in the reachable grid.
     *
     * Since every cell can reach every other cell in a rectangular
     * grid using valid horizontal and vertical movements, -1
     * effectively means that no zero exists.
     */
    private int bfsFromCell(int[][] mat, int startRow, int startCol) {

        int rows = mat.length;
        int cols = mat[0].length;

        /*
         * Every independent BFS needs its own visited array.
         *
         * We cannot reuse visited between starting cells because
         * each BFS represents an independent shortest-path search.
         */
        boolean[][] visited = new boolean[rows][cols];

        // FIFO queue ensures that cells are processed by increasing distance.
        Queue<CellWithDistance> queue = new ArrayDeque<>();

        // Add the starting cell at distance 0.
        queue.offer(new CellWithDistance(startRow, startCol, 0));

        // Mark the starting cell visited when enqueuing it.
        visited[startRow][startCol] = true;

        /*
         * BFS traversal.
         *
         * Each queue element already stores its distance from
         * the starting cell.
         */
        while (!queue.isEmpty()) {

            CellWithDistance current = queue.poll();

            int currentRow = current.row();
            int currentCol = current.col();
            int currentDistance = current.distance();

            /*
             * Check whether the current cell is a zero.
             *
             * Because BFS explores in increasing distance order,
             * this is guaranteed to be the nearest zero.
             */
            if (mat[currentRow][currentCol] == 0) {
                return currentDistance;
            }

            // Explore all four neighbors.
            for (int[] direction : DIRECTIONS) {

                int neighborRow = currentRow + direction[0];
                int neighborCol = currentCol + direction[1];

                // Ignore neighbors outside the matrix.
                if (!isInsideMatrix(neighborRow, neighborCol, rows, cols)) {
                    continue;
                }

                // Do not process a cell that has already been visited.
                if (visited[neighborRow][neighborCol]) {
                    continue;
                }

                /*
                 * Mark visited BEFORE enqueueing.
                 *
                 * This ensures that a cell cannot be inserted into
                 * the queue multiple times by different neighbors.
                 */
                visited[neighborRow][neighborCol] = true;

                // Every movement to a neighboring cell costs 1.
                int neighborDistance = currentDistance + 1;

                // Add the neighboring cell to the queue.
                queue.offer(new CellWithDistance(
                        neighborRow,
                        neighborCol,
                        neighborDistance
                ));
            }
        }

        // No zero was found.
        return -1;
    }


    // =========================================================================
    // APPROACH 2: MULTI-SOURCE BFS - WITH EXPLICIT VISITED ARRAY
    // =========================================================================
    //
    // This is the optimal graph traversal approach.
    //
    //
    // INTUITION:
    //
    // Instead of running BFS independently from every cell,
    // start BFS simultaneously from ALL cells containing zero.
    //
    // Every zero is a source.
    //
    // We insert all zero cells into the same queue initially.
    //
    // Then perform one normal BFS traversal.
    //
    //
    // WHY DOES MULTI-SOURCE BFS WORK?
    //
    // Consider:
    //
    //     0  0  0
    //     0  1  0
    //     1  1  1
    //
    // Initially, queue contains:
    //
    //     (0,0), (0,1), (0,2), (1,0), (1,2)
    //
    // All these cells have distance 0.
    //
    // BFS expands outward from all of them simultaneously.
    //
    // Level 0:
    //     All initially discovered zero cells.
    //
    // Level 1:
    //     All cells adjacent to at least one zero.
    //
    // Level 2:
    //     Cells whose nearest zero is at distance 2.
    //
    // And so on.
    //
    // Every cell is assigned its distance when it is first discovered.
    //
    // Because BFS uses FIFO, the first discovery is guaranteed
    // to be the shortest distance to any source.
    //
    //
    // WHY NOT RUN BFS FROM EACH ZERO INDEPENDENTLY?
    //
    // We could, but that would repeat work.
    //
    // Multi-source BFS combines all sources into one traversal.
    //
    //
    // ALGORITHM:
    //
    // PHASE 1:
    //     Traverse the entire matrix.
    //
    //     For every zero:
    //         Add it to the queue.
    //         Mark it visited.
    //         Set its distance to 0.
    //
    // PHASE 2:
    //     Perform BFS.
    //
    //     For every current cell:
    //         Explore its four neighbors.
    //
    //         If a neighbor is valid and not visited:
    //             Mark it visited.
    //             distance[neighbor] = distance[current] + 1.
    //             Add it to the queue.
    //
    //
    // COMPLEXITY:
    //
    // TIME: O(m * n)
    //
    // Initial traversal:
    //     O(m * n)
    //
    // BFS:
    //     Every cell is inserted into the queue at most once.
    //     Every cell is removed from the queue at most once.
    //     Every cell checks at most four neighbors.
    //
    //     O(4 * m * n) = O(m * n)
    //
    // Total:
    //     O(m * n)
    //
    //
    // SPACE: O(m * n)
    //
    // visited[][]:
    //     O(m * n)
    //
    // Queue:
    //     O(m * n) worst case.
    //
    // Distance matrix:
    //     O(m * n), which is the returned output.
    //
    // Auxiliary space excluding the returned distance matrix:
    //     O(m * n).


    public int[][] updateMatrixMultiSourceBFS(int[][] mat) {

        if (mat == null || mat.length == 0 || mat[0].length == 0) {
            return mat;
        }

        int rows = mat.length;
        int cols = mat[0].length;

        int[][] distance = new int[rows][cols];

        // Explicitly tracks whether a cell has already been discovered.
        boolean[][] visited = new boolean[rows][cols];

        // Queue contains all discovered cells waiting to be processed.
        Queue<Cell> queue = new ArrayDeque<>();

        /*
         * PHASE 1: INITIALIZE ALL SOURCES
         *
         * We must add ALL zero cells before beginning BFS.
         *
         * This is what makes the traversal multi-source BFS.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                if (mat[row][col] == 0) {

                    // Every zero is a source with distance 0.
                    distance[row][col] = 0;

                    // Mark the source as discovered.
                    visited[row][col] = true;

                    // Insert the source into the initial BFS queue.
                    queue.offer(new Cell(row, col));

                } else {

                    /*
                     * -1 indicates that the cell has not yet
                     * received a valid distance.
                     *
                     * This also handles the case where the matrix
                     * contains no zero.
                     */
                    distance[row][col] = -1;
                }
            }
        }

        /*
         * PHASE 2: MULTI-SOURCE BFS
         */
        while (!queue.isEmpty()) {

            // Remove the next discovered cell.
            Cell current = queue.poll();

            int currentRow = current.row();
            int currentCol = current.col();

            // Explore all four adjacent cells.
            for (int[] direction : DIRECTIONS) {

                int neighborRow = currentRow + direction[0];
                int neighborCol = currentCol + direction[1];

                // Check matrix boundaries.
                if (!isInsideMatrix(neighborRow, neighborCol, rows, cols)) {
                    continue;
                }

                // Skip cells that have already been discovered.
                if (visited[neighborRow][neighborCol]) {
                    continue;
                }

                /*
                 * Mark the neighboring cell as visited immediately.
                 *
                 * Why?
                 *
                 * The same cell can be reached from multiple neighbors.
                 *
                 * Marking it immediately ensures that it is inserted
                 * into the queue only once.
                 */
                visited[neighborRow][neighborCol] = true;

                /*
                 * Assign its shortest distance.
                 *
                 * The current cell already has its shortest distance.
                 *
                 * Every adjacent movement costs 1.
                 *
                 * Therefore:
                 *
                 * distance[neighbor] = distance[current] + 1
                 */
                distance[neighborRow][neighborCol] =
                        distance[currentRow][currentCol] + 1;

                // Add the discovered cell to the BFS queue.
                queue.offer(new Cell(neighborRow, neighborCol));
            }
        }

        return distance;
    }


    // =========================================================================
    // APPROACH 3: MULTI-SOURCE BFS - DISTANCE MATRIX AS VISITED ARRAY
    // =========================================================================
    //
    // This is a cleaner and slightly more space-efficient implementation
    // of multi-source BFS.
    //
    //
    // OBSERVATION:
    //
    // In Approach 2, we maintain:
    //
    //     boolean[][] visited
    //
    // But we also maintain:
    //
    //     int[][] distance
    //
    // Both structures tell us whether a cell has already been discovered.
    //
    // If:
    //
    //     distance[row][col] == -1
    //
    // It means the cell has not been discovered yet.
    //
    // If:
    //
    //     distance[row][col] >= 0
    //
    // It means the cell has already been discovered.
    //
    // Therefore, the distance matrix itself can act as the visited array.
    //
    //
    // INITIALIZATION:
    //
    //     Zero cell:
    //         distance = 0
    //         Add to queue.
    //
    //     Other cells:
    //         distance = -1
    //
    //
    // DURING BFS:
    //
    //     If distance[neighbor] == -1:
    //
    //         It has not been discovered.
    //
    //         Assign:
    //             distance[neighbor] = distance[current] + 1
    //
    //         Enqueue it.
    //
    //
    // WHY IS FIRST DISCOVERY OPTIMAL?
    //
    // Every source begins at distance 0.
    //
    // FIFO processing guarantees that cells are processed in
    // non-decreasing distance order.
    //
    // Therefore, the first time we discover a cell, we have
    // already found the minimum distance from any source.
    //
    // We never need to update that distance again.
    //
    //
    // IMPORTANT:
    //
    // This approach works because every edge has equal weight (1).
    //
    // For graphs with different edge weights, first discovery
    // in ordinary BFS is not necessarily optimal.
    //
    //
    // COMPLEXITY:
    //
    // TIME: O(m * n)
    //
    // Every cell is inserted and removed at most once.
    // Every cell checks at most four neighbors.
    //
    //
    // SPACE: O(m * n)
    //
    // Queue:
    //     O(m * n) worst case.
    //
    // Distance matrix:
    //     O(m * n), returned output.
    //
    // Additional auxiliary space excluding output:
    //     O(m * n) for the queue.
    //
    // Compared with Approach 2, we eliminate the separate visited[][] array.


    public int[][] updateMatrixBFSOptimized(int[][] mat) {

        if (mat == null || mat.length == 0 || mat[0].length == 0) {
            return mat;
        }

        int rows = mat.length;
        int cols = mat[0].length;

        int[][] distance = new int[rows][cols];

        Queue<Cell> queue = new ArrayDeque<>();

        /*
         * PHASE 1: INITIALIZE DISTANCES AND SOURCES
         *
         * -1 means undiscovered.
         *  0 means source cell.
         *
         * Every zero cell is added to the initial queue.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                if (mat[row][col] == 0) {

                    distance[row][col] = 0;

                    queue.offer(new Cell(row, col));

                } else {

                    // Not discovered yet.
                    distance[row][col] = -1;
                }
            }
        }

        /*
         * PHASE 2: MULTI-SOURCE BFS
         */
        while (!queue.isEmpty()) {

            Cell current = queue.poll();

            int currentRow = current.row();
            int currentCol = current.col();

            // Explore all four directions.
            for (int[] direction : DIRECTIONS) {

                int neighborRow = currentRow + direction[0];
                int neighborCol = currentCol + direction[1];

                // Ignore out-of-bound positions.
                if (!isInsideMatrix(neighborRow, neighborCol, rows, cols)) {
                    continue;
                }

                /*
                 * Check whether the neighbor is undiscovered.
                 *
                 * We use distance == -1 instead of a separate
                 * visited[][] array.
                 */
                if (distance[neighborRow][neighborCol] != -1) {
                    continue;
                }

                /*
                 * FIRST DISCOVERY:
                 *
                 * Since this is multi-source BFS with unit edge weights,
                 * the first discovery is guaranteed to be the shortest.
                 *
                 * So we can permanently assign the distance.
                 */
                distance[neighborRow][neighborCol] =
                        distance[currentRow][currentCol] + 1;

                /*
                 * The cell is now marked as discovered.
                 *
                 * Add it to the queue so that it can spread its
                 * distance information to its neighbors.
                 */
                queue.offer(new Cell(neighborRow, neighborCol));
            }
        }

        return distance;
    }


    // =========================================================================
    // APPROACH 4: DYNAMIC PROGRAMMING - TWO-PASS APPROACH
    // =========================================================================
    //
    // This is another optimal O(m * n) approach.
    //
    // Unlike BFS, we do not use a queue.
    //
    // Instead, we make two directional passes over the matrix.
    //
    //
    // CORE INTUITION:
    //
    // The distance of a cell depends on the distances of its neighbors.
    //
    // For a cell (row, col):
    //
    // Its possible shortest distance can come through:
    //
    //     Up:
    //         dp[row - 1][col] + 1
    //
    //     Down:
    //         dp[row + 1][col] + 1
    //
    //     Left:
    //         dp[row][col - 1] + 1
    //
    //     Right:
    //         dp[row][col + 1] + 1
    //
    // Therefore:
    //
    // dp[row][col] =
    //     min(
    //         top + 1,
    //         bottom + 1,
    //         left + 1,
    //         right + 1
    //     )
    //
    //
    // PROBLEM:
    //
    // We cannot calculate all four directions in a single
    // straightforward row-by-row traversal because some neighbors
    // have not been processed yet.
    //
    // SOLUTION:
    //
    // Use two passes.
    //
    //
    // -----------------------------------------------------------
    // INITIALIZATION
    // -----------------------------------------------------------
    //
    // For every cell:
    //
    //     If mat[row][col] == 0:
    //         dp[row][col] = 0
    //
    //     Otherwise:
    //         dp[row][col] = INF
    //
    // INF represents an initially unknown distance.
    //
    // We use:
    //
    //     INF = rows + cols
    //
    // Why is this sufficient?
    //
    // The maximum possible Manhattan distance between two cells
    // in an m x n grid is:
    //
    //     (m - 1) + (n - 1)
    //
    //     = m + n - 2
    //
    // Therefore, rows + cols is larger than every possible
    // shortest distance when at least one zero exists.
    //
    //
    // -----------------------------------------------------------
    // PASS 1: TOP-LEFT TO BOTTOM-RIGHT
    // -----------------------------------------------------------
    //
    // Traversal order:
    //
    //     row = 0 to m - 1
    //     col = 0 to n - 1
    //
    // At each cell, we have already processed:
    //
    //     TOP  -> dp[row - 1][col]
    //     LEFT -> dp[row][col - 1]
    //
    // Therefore:
    //
    //     dp[row][col] =
    //         min(
    //             dp[row][col],
    //             dp[row - 1][col] + 1,
    //             dp[row][col - 1] + 1
    //         )
    //
    //
    // Why not bottom and right?
    //
    // Those cells have not been processed yet in this traversal.
    //
    //
    // -----------------------------------------------------------
    // PASS 2: BOTTOM-RIGHT TO TOP-LEFT
    // -----------------------------------------------------------
    //
    // Traversal order:
    //
    //     row = m - 1 to 0
    //     col = n - 1 to 0
    //
    // At each cell, we have already processed:
    //
    //     BOTTOM -> dp[row + 1][col]
    //     RIGHT  -> dp[row][col + 1]
    //
    // Therefore:
    //
    //     dp[row][col] =
    //         min(
    //             dp[row][col],
    //             dp[row + 1][col] + 1,
    //             dp[row][col + 1] + 1
    //         )
    //
    //
    // This pass can improve distances obtained during the first pass.
    //
    //
    // WHY ARE TWO PASSES SUFFICIENT?
    //
    // Every shortest path to a zero can be represented by a sequence
    // of horizontal and vertical movements.
    //
    // A shortest Manhattan path can always be arranged so that
    // horizontal and vertical movement segments follow a monotonic
    // direction from the starting cell to the target cell.
    //
    // Depending on the relative position of the nearest zero:
    //
    //     - A top-left zero can be handled by the forward pass.
    //     - A bottom-right zero can be handled by the backward pass.
    //     - A top-right zero can be propagated by the backward pass.
    //     - A bottom-left zero can be propagated by the forward pass.
    //
    // Considering all four directions across the two passes gives
    // the correct shortest distance to the nearest zero.
    //
    //
    // COMPLEXITY:
    //
    // TIME: O(m * n)
    //
    // Initialization:
    //     O(m * n)
    //
    // Forward pass:
    //     O(m * n)
    //
    // Backward pass:
    //     O(m * n)
    //
    // Total:
    //     O(m * n)
    //
    //
    // SPACE: O(m * n)
    //
    // The dp[][] matrix stores the result.
    //
    // No queue, stack or visited array is required.
    //
    // Auxiliary space excluding the returned matrix:
    //     O(1).
    //
    // Total space including the returned matrix:
    //     O(m * n).


    public int[][] updateMatrixDP(int[][] mat) {

        if (mat == null || mat.length == 0 || mat[0].length == 0) {
            return mat;
        }

        int rows = mat.length;
        int cols = mat[0].length;

        /*
         * INF must be greater than the maximum possible valid distance.
         *
         * Maximum Manhattan distance = rows + cols - 2.
         *
         * Hence rows + cols is a safe initial value.
         */
        int INF = rows + cols;

        int[][] dp = new int[rows][cols];

        boolean hasZero = false;

        /*
         * PHASE 1: INITIALIZE THE DP MATRIX
         *
         * Zero cells have distance 0.
         * Other cells initially have an unknown distance (INF).
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                if (mat[row][col] == 0) {

                    dp[row][col] = 0;
                    hasZero = true;

                } else {

                    dp[row][col] = INF;
                }
            }
        }

        /*
         * If there is no zero, no cell has a reachable zero.
         *
         * Return -1 for every cell.
         *
         * The original problem guarantees at least one zero,
         * but this makes the implementation robust.
         */
        if (!hasZero) {

            for (int row = 0; row < rows; row++) {
                Arrays.fill(dp[row], -1);
            }

            return dp;
        }

        // =========================================================
        // PHASE 2: FIRST PASS - TOP-LEFT TO BOTTOM-RIGHT
        // =========================================================
        //
        // Traversal order:
        //
        //     (0,0) -> (0,n-1)
        //     (1,0) -> (1,n-1)
        //     ...
        //     (m-1,0) -> (m-1,n-1)
        //
        // At this point:
        //
        //     TOP and LEFT neighbors have already been processed.
        //
        // Therefore, use only TOP and LEFT to improve the distance.
        //
        // We skip cells containing zero because their distance
        // is already optimal (0).

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                // A zero always has distance 0.
                if (dp[row][col] == 0) {
                    continue;
                }

                /*
                 * Candidate 1: Reach the current cell from TOP.
                 *
                 * The top cell has already been processed.
                 *
                 * distance(current) =
                 *     distance(top) + 1
                 */
                if (row > 0) {

                    dp[row][col] = Math.min(
                            dp[row][col],
                            dp[row - 1][col] + 1
                    );
                }

                /*
                 * Candidate 2: Reach the current cell from LEFT.
                 *
                 * The left cell has already been processed.
                 *
                 * distance(current) =
                 *     distance(left) + 1
                 */
                if (col > 0) {

                    dp[row][col] = Math.min(
                            dp[row][col],
                            dp[row][col - 1] + 1
                    );
                }
            }
        }

        // =========================================================
        // PHASE 3: SECOND PASS - BOTTOM-RIGHT TO TOP-LEFT
        // =========================================================
        //
        // Traversal order:
        //
        //     (m-1,n-1) -> (m-1,0)
        //     ...
        //     (0,n-1) -> (0,0)
        //
        // At this point:
        //
        //     BOTTOM and RIGHT neighbors have already been processed.
        //
        // Therefore, use BOTTOM and RIGHT to improve the distances
        // calculated during the first pass.
        //
        // IMPORTANT:
        //
        // We do not reset the dp values.
        //
        // We use Math.min() because we want to preserve whichever
        // distance is smaller:
        //
        //     - The distance calculated during the first pass.
        //     - The distance obtained using the bottom neighbor.
        //     - The distance obtained using the right neighbor.

        for (int row = rows - 1; row >= 0; row--) {

            for (int col = cols - 1; col >= 0; col--) {

                // A zero always has distance 0.
                if (dp[row][col] == 0) {
                    continue;
                }

                /*
                 * Candidate 3: Reach the current cell from BOTTOM.
                 *
                 * distance(current) =
                 *     distance(bottom) + 1
                 */
                if (row < rows - 1) {

                    dp[row][col] = Math.min(
                            dp[row][col],
                            dp[row + 1][col] + 1
                    );
                }

                /*
                 * Candidate 4: Reach the current cell from RIGHT.
                 *
                 * distance(current) =
                 *     distance(right) + 1
                 */
                if (col < cols - 1) {

                    dp[row][col] = Math.min(
                            dp[row][col],
                            dp[row][col + 1] + 1
                    );
                }
            }
        }

        return dp;
    }


    // =========================================================================
    // APPROACH 4B: DYNAMIC PROGRAMMING - TWO-PASS, IN-PLACE
    // =========================================================================
    //
    // This is an additional variation of the previous DP approach.
    //
    // Instead of creating a separate dp[][] matrix, we modify mat itself.
    //
    // The input matrix becomes the output matrix.
    //
    //
    // INITIALIZATION:
    //
    //     0 -> Keep as 0.
    //     1 -> Change to INF.
    //
    // Then perform the same two directional passes.
    //
    //
    // SPACE COMPLEXITY:
    //
    //     O(1) auxiliary space.
    //
    // We only use a few variables.
    //
    // IMPORTANT:
    //
    // This method modifies the original input matrix.
    //
    // Use this variation only when modifying the input is acceptable.
    //
    // Time complexity remains O(m * n).


    public int[][] updateMatrixDPInPlace(int[][] mat) {

        if (mat == null || mat.length == 0 || mat[0].length == 0) {
            return mat;
        }

        int rows = mat.length;
        int cols = mat[0].length;

        int INF = rows + cols;

        boolean hasZero = false;

        /*
         * PHASE 1: INITIALIZATION
         *
         * Preserve zeros.
         * Replace ones with INF.
         *
         * We are effectively converting the input matrix into
         * the initial DP matrix.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                if (mat[row][col] == 0) {

                    hasZero = true;

                } else {

                    mat[row][col] = INF;
                }
            }
        }

        // Handle the case where the matrix contains no zero.
        if (!hasZero) {

            for (int row = 0; row < rows; row++) {
                Arrays.fill(mat[row], -1);
            }

            return mat;
        }

        /*
         * PHASE 2: FORWARD PASS
         *
         * Top-left to bottom-right.
         *
         * Use top and left neighbors.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                if (mat[row][col] == 0) {
                    continue;
                }

                if (row > 0) {

                    mat[row][col] = Math.min(
                            mat[row][col],
                            mat[row - 1][col] + 1
                    );
                }

                if (col > 0) {

                    mat[row][col] = Math.min(
                            mat[row][col],
                            mat[row][col - 1] + 1
                    );
                }
            }
        }

        /*
         * PHASE 3: BACKWARD PASS
         *
         * Bottom-right to top-left.
         *
         * Use bottom and right neighbors.
         */
        for (int row = rows - 1; row >= 0; row--) {

            for (int col = cols - 1; col >= 0; col--) {

                if (mat[row][col] == 0) {
                    continue;
                }

                if (row < rows - 1) {

                    mat[row][col] = Math.min(
                            mat[row][col],
                            mat[row + 1][col] + 1
                    );
                }

                if (col < cols - 1) {

                    mat[row][col] = Math.min(
                            mat[row][col],
                            mat[row][col + 1] + 1
                    );
                }
            }
        }

        return mat;
    }


    // =========================================================================
    // APPROACH 5: DFS WITH MEMOIZATION - WHY THE ORIGINAL VERSION IS INVALID
    // =========================================================================
    //
    // The following recurrence might look reasonable:
    //
    //     dfs(row, col) =
    //
    //         1 + min(
    //             dfs(row - 1, col),
    //             dfs(row + 1, col),
    //             dfs(row, col - 1),
    //             dfs(row, col + 1)
    //         )
    //
    //     Base case:
    //         If mat[row][col] == 0:
    //             return 0
    //
    // The problem is that this recurrence contains CYCLIC DEPENDENCIES.
    //
    //
    // EXAMPLE:
    //
    //     1  1
    //     1  0
    //
    // Suppose DFS starts at (0,0).
    //
    // It might explore:
    //
    //     dfs(0,0)
    //         -> dfs(0,1)
    //             -> dfs(1,1)
    //
    // But while exploring dfs(0,1), it might also explore:
    //
    //     dfs(0,1)
    //         -> dfs(0,0)
    //
    // Which results in:
    //
    //     dfs(0,0) -> dfs(0,1) -> dfs(0,0) -> ...
    //
    // The recursion can continue indefinitely.
    //
    //
    // WHY DOES NORMAL MEMOIZATION NOT SOLVE THIS?
    //
    // In ordinary DP, memoization works especially well when
    // subproblems form a DAG (Directed Acyclic Graph).
    //
    // A subproblem is calculated after all dependencies are resolved.
    //
    // Here, each cell can depend on its neighbors, and those neighbors
    // can depend back on the original cell.
    //
    // There is no natural topological evaluation order.
    //
    // Simply checking:
    //
    //     if (memo[row][col] != -1)
    //
    // is insufficient because the current cell might still be
    // under computation when another recursive call reaches it.
    //
    //
    // CAN WE USE DFS FOR THIS PROBLEM?
    //
    // Yes, DFS can be used to explore paths, but a naive recursive
    // memoized recurrence over all four directions is not a correct
    // general solution.
    //
    // For this unweighted shortest-path problem, multi-source BFS
    // is the natural solution.
    //
    // For weighted shortest-path problems with non-negative edge
    // weights, Dijkstra's algorithm is generally appropriate.
    //
    // Therefore, we intentionally do not provide an incorrect
    // DFS memoization implementation here.


    // =========================================================================
    // COMMON HELPER METHODS
    // =========================================================================

    /*
     * Checks whether the given cell coordinates are inside the matrix.
     */
    private static boolean isInsideMatrix(
            int row,
            int col,
            int rows,
            int cols) {

        return row >= 0 &&
                row < rows &&
                col >= 0 &&
                col < cols;
    }


    // =========================================================================
    // TESTING
    // =========================================================================

    public static void main(String[] args) {

        MatrixAllSolutions solution = new MatrixAllSolutions();

        /*
         * TEST CASE 1
         *
         * Input:
         *
         *     0  0  0
         *     0  1  0
         *     1  1  1
         *
         * Expected:
         *
         *     0  0  0
         *     0  1  0
         *     1  2  1
         */

        int[][] matrix1 = {
                { 0, 0, 0 },
                { 0, 1, 0 },
                { 1, 1, 1 }
        };

        int[][] expected1 = {
                { 0, 0, 0 },
                { 0, 1, 0 },
                { 1, 2, 1 }
        };

        System.out.println("TEST CASE 1");

        System.out.println("\nInput:");
        printMatrix(matrix1);

        System.out.println("\nApproach 1 - Brute Force BFS:");
        printAndVerify(solution.updateMatrixBruteForce(matrix1), expected1);

        System.out.println("\nApproach 2 - Multi-source BFS with visited:");
        printAndVerify(solution.updateMatrixMultiSourceBFS(matrix1), expected1);

        System.out.println("\nApproach 3 - Multi-source BFS without visited:");
        printAndVerify(solution.updateMatrixBFSOptimized(matrix1), expected1);

        System.out.println("\nApproach 4 - Two-pass DP:");
        printAndVerify(solution.updateMatrixDP(matrix1), expected1);

        System.out.println("\nApproach 4B - Two-pass DP in-place:");

        int[][] inPlaceMatrix1 = copyMatrix(matrix1);

        printAndVerify(
                solution.updateMatrixDPInPlace(inPlaceMatrix1),
                expected1
        );


        /*
         * TEST CASE 2
         *
         * All cells are zero.
         *
         * Expected:
         *
         *     0  0
         *     0  0
         */

        int[][] matrix2 = {
                { 0, 0 },
                { 0, 0 }
        };

        int[][] expected2 = {
                { 0, 0 },
                { 0, 0 }
        };

        System.out.println("\n\nTEST CASE 2 - All zeros");

        System.out.println("\nInput:");
        printMatrix(matrix2);

        System.out.println("\nMulti-source BFS:");
        printAndVerify(solution.updateMatrixBFSOptimized(matrix2), expected2);

        System.out.println("\nTwo-pass DP:");
        printAndVerify(solution.updateMatrixDP(matrix2), expected2);


        /*
         * TEST CASE 3
         *
         * A single row containing one zero.
         *
         * Input:
         *
         *     0  1  1  1  0  1  1
         *
         * Expected:
         *
         *     0  1  2  1  0  1  2
         */

        int[][] matrix3 = {
                { 0, 1, 1, 1, 0, 1, 1 }
        };

        int[][] expected3 = {
                { 0, 1, 2, 1, 0, 1, 2 }
        };

        System.out.println("\n\nTEST CASE 3 - Single row");

        System.out.println("\nInput:");
        printMatrix(matrix3);

        System.out.println("\nMulti-source BFS:");
        printAndVerify(solution.updateMatrixBFSOptimized(matrix3), expected3);

        System.out.println("\nTwo-pass DP:");
        printAndVerify(solution.updateMatrixDP(matrix3), expected3);


        /*
         * TEST CASE 4
         *
         * Matrix containing no zero.
         *
         * This case is outside the original LeetCode constraints,
         * but our implementations handle it.
         *
         * Expected:
         *
         *     -1  -1
         *     -1  -1
         */

        int[][] matrix4 = {
                { 1, 1 },
                { 1, 1 }
        };

        int[][] expected4 = {
                { -1, -1 },
                { -1, -1 }
        };

        System.out.println("\n\nTEST CASE 4 - No zeros");

        System.out.println("\nInput:");
        printMatrix(matrix4);

        System.out.println("\nBrute Force BFS:");
        printAndVerify(solution.updateMatrixBruteForce(matrix4), expected4);

        System.out.println("\nMulti-source BFS:");
        printAndVerify(solution.updateMatrixBFSOptimized(matrix4), expected4);

        System.out.println("\nTwo-pass DP:");
        printAndVerify(solution.updateMatrixDP(matrix4), expected4);
    }


    /*
     * Prints the actual result and verifies it against the expected matrix.
     */
    private static void printAndVerify(int[][] actual, int[][] expected) {

        printMatrix(actual);

        boolean passed = Arrays.deepEquals(actual, expected);

        System.out.println("Passed: " + passed);
    }


    /*
     * Prints a two-dimensional matrix.
     */
    private static void printMatrix(int[][] matrix) {

        for (int[] row : matrix) {

            System.out.println(Arrays.toString(row));
        }
    }


    /*
     * Creates a deep copy of the matrix.
     *
     * Used when testing in-place DP because that approach modifies
     * its input matrix.
     */
    private static int[][] copyMatrix(int[][] matrix) {

        int rows = matrix.length;
        int[][] copy = new int[rows][];

        for (int row = 0; row < rows; row++) {

            copy[row] = Arrays.copyOf(
                    matrix[row],
                    matrix[row].length
            );
        }

        return copy;
    }
}


/*
 * ============================================================================
 * FINAL COMPLEXITY COMPARISON
 * ============================================================================
 *
 * Let:
 *
 *     m = Number of rows.
 *     n = Number of columns.
 *     N = m * n = Total number of cells.
 *
 *
 * APPROACH 1: BRUTE FORCE BFS
 *
 *     Time: O((m * n)^2)
 *     Auxiliary Space: O(m * n)
 *
 *     Runs an independent BFS from every cell containing 1.
 *
 *
 * APPROACH 2: MULTI-SOURCE BFS WITH VISITED
 *
 *     Time: O(m * n)
 *     Auxiliary Space: O(m * n)
 *
 *     Runs one BFS from all zero cells simultaneously.
 *
 *
 * APPROACH 3: MULTI-SOURCE BFS WITHOUT VISITED
 *
 *     Time: O(m * n)
 *     Auxiliary Space: O(m * n)
 *
 *     Uses distance[][] itself to identify discovered cells.
 *
 *
 * APPROACH 4: TWO-PASS DYNAMIC PROGRAMMING
 *
 *     Time: O(m * n)
 *     Auxiliary Space: O(1), excluding the returned DP matrix.
 *
 *     Uses two directional passes to calculate shortest distances.
 *
 *
 * APPROACH 4B: TWO-PASS DYNAMIC PROGRAMMING IN-PLACE
 *
 *     Time: O(m * n)
 *     Auxiliary Space: O(1).
 *
 *     Modifies the input matrix and returns it as the result.
 *
 *
 * ============================================================================
 * IMPORTANT INTERVIEW TAKEAWAYS
 * ============================================================================
 *
 * 1. Recognize this as a shortest-distance-to-nearest-source problem.
 *
 * 2. When multiple source nodes exist and all edges have equal weight,
 *    think about MULTI-SOURCE BFS.
 *
 * 3. Add all source nodes to the queue before starting BFS.
 *
 * 4. BFS guarantees that the first discovery of a cell gives its
 *    shortest distance from the nearest source.
 *
 * 5. A separate visited[][] array is not always necessary.
 *    A distance matrix initialized with -1 can also indicate
 *    whether a cell has already been discovered.
 *
 * 6. For grid DP, carefully identify which neighboring states have
 *    already been calculated based on traversal direction.
 *
 * 7. Forward pass:
 *       Top + Left.
 *
 * 8. Backward pass:
 *       Bottom + Right.
 *
 * 9. Do not blindly apply DFS + memoization to shortest-path problems
 *    when the state dependencies contain cycles.
 *
 *
 * RECOMMENDATION:
 *
 * For interviews, prioritize:
 *
 *     1. Multi-source BFS without a separate visited array.
 *     2. Two-pass DP.
 *     3. Brute-force BFS to understand why multi-source BFS is better.
 *
 * Multi-source BFS is the most reusable pattern to master because
 * it appears in many graph and grid problems.
 */
