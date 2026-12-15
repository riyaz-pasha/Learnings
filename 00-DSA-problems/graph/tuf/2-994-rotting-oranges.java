
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

class RottingOranges {

    /*
     * You are given an m x n grid where each cell can have one of three values:
     * 
     * 0 representing an empty cell,
     * 1 representing a fresh orange, or
     * 2 representing a rotten orange.
     * Every minute, any fresh orange that is 4-directionally adjacent to a rotten
     * orange becomes rotten.
     * 
     * Return the minimum number of minutes that must elapse until no cell has a
     * fresh orange. If this is impossible, return -1.
     * 
     * Example 1:
     * Input: grid = [[2,1,1],[1,1,0],[0,1,1]]
     * Output: 4
     * 
     * Example 2:
     * Input: grid = [[2,1,1],[0,1,1],[1,0,1]]
     * Output: -1
     * Explanation: The orange in the bottom left corner (row 2, column 0) is never
     * rotten, because rotting only happens 4-directionally.
     * 
     * Example 3:
     * Input: grid = [[0,2]]
     * Output: 0
     * Explanation: Since there are already no fresh oranges at minute 0, the answer
     * is just 0.
     */

    public int orangesRotting(int[][] grid) {
        // first traverse the grid and count total fresh oranges and put rotten oranges
        // in a queue. and also mark these rotten oranges visited
        // next we perform bfs traversal on this queue check if neighbors can be rotten
        // if yes then we mark that as rotten and add it to the queue

        int rows = grid.length;
        int cols = grid[0].length;
        int freshOrangesCount = 0;
        Queue<int[]> queue = new LinkedList<>();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grid[row][col] == 2) {
                    queue.add(new int[] { row, col });
                }
                if (grid[row][col] == 1) {
                    freshOrangesCount++;
                }
            }
        }

        if (freshOrangesCount == 0)
            return 0; // no fresh oranges => 0 minutes

        int minutes = 0;
        int[][] directions = new int[][] { { -1, 0 }, { 0, 1 }, { 0, -1 }, { 1, 0 } };

        while (!queue.isEmpty()) {
            int n = queue.size();
            boolean anyRot = false; // track if this minute causes any rot

            for (int i = 0; i < n; i++) {
                int[] pos = queue.poll();
                for (int[] dir : directions) {
                    int newRow = pos[0] + dir[0];
                    int newCol = pos[1] + dir[1];
                    if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols && grid[newRow][newCol] == 1) {
                        grid[newRow][newCol] = 2;
                        queue.add(new int[] { newRow, newCol });
                        anyRot = true;
                        freshOrangesCount--;
                    }
                }
            }
            if (anyRot) {
                minutes++;
            }
            if (freshOrangesCount == 0)
                return minutes;
        }

        return -1;
    }

}









































import java.util.ArrayDeque;
import java.util.Queue;

class RottingOrangesBFS {

    /*
     * Problem:
     *
     * Each cell can contain:
     * 0 -> Empty cell
     * 1 -> Fresh orange
     * 2 -> Rotten orange
     *
     * Every minute, a fresh orange adjacent to any rotten orange
     * becomes rotten.
     *
     * Return the minimum number of minutes required to rot all oranges.
     * Return -1 if it is impossible.
     *
     *
     * APPROACH: MULTI-SOURCE BFS
     *
     * Intuition:
     *
     * All initially rotten oranges start spreading simultaneously.
     *
     * Therefore, instead of starting BFS independently from every
     * rotten orange, we insert ALL initially rotten oranges into
     * one queue.
     *
     * We process the queue level by level:
     *
     * Level 0 -> Initially rotten oranges.
     * Level 1 -> Oranges that become rotten after 1 minute.
     * Level 2 -> Oranges that become rotten after 2 minutes.
     * ...
     *
     * Every BFS level represents one minute.
     *
     *
     * IMPORTANT:
     *
     * We mark an orange as rotten when inserting it into the queue,
     * not when removing it.
     *
     * This ensures that the same orange is never inserted multiple
     * times by different rotten neighbors.
     */

    // Four possible movement directions: up, down, left and right.
    private static final int[][] DIRECTIONS = {
            { -1, 0 },  // Up
            { 1, 0 },   // Down
            { 0, -1 },  // Left
            { 0, 1 }    // Right
    };

    // Represents a cell using its row and column.
    private record Cell(int row, int col) {
    }

    public int orangesRotting(int[][] grid) {

        // Defensive check. LeetCode guarantees a non-empty grid.
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return 0;
        }

        int rows = grid.length;
        int cols = grid[0].length;

        // Stores all initially rotten oranges.
        // ArrayDeque is generally preferable to LinkedList for queue operations.
        Queue<Cell> queue = new ArrayDeque<>();

        // Tracks the number of fresh oranges remaining.
        int freshOrangesRemaining = 0;

        /*
         * PHASE 1: INITIALIZE BFS
         *
         * Traverse the entire grid:
         *
         * 1. Add every initially rotten orange to the queue.
         * 2. Count all fresh oranges.
         *
         * We must insert ALL rotten oranges before starting BFS
         * because they all spread simultaneously.
         */

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {

                if (grid[row][col] == 2) {

                    // This orange is already rotten.
                    // Add it as a BFS starting point.
                    queue.offer(new Cell(row, col));

                } else if (grid[row][col] == 1) {

                    // Count fresh oranges so that we can determine
                    // whether all oranges have eventually become rotten.
                    freshOrangesRemaining++;
                }
            }
        }

        // No fresh oranges exist, so no time is required.
        if (freshOrangesRemaining == 0) {
            return 0;
        }

        // Tracks the number of completed infection minutes.
        int minutes = 0;

        /*
         * PHASE 2: MULTI-SOURCE BFS
         *
         * Process the queue level by level.
         *
         * IMPORTANT:
         *
         * queue.size() at the beginning of each iteration represents
         * the number of oranges that were already rotten at the
         * beginning of this minute.
         *
         * We process exactly those oranges during this iteration.
         *
         * Any newly rotten orange is inserted into the queue and
         * will be processed in the NEXT iteration (next minute).
         */

        while (!queue.isEmpty() && freshOrangesRemaining > 0) {

            // Capture the number of oranges in the current BFS level.
            int currentLevelSize = queue.size();

            // Indicates whether at least one fresh orange became rotten
            // during this minute.
            boolean orangeRottedThisMinute = false;

            /*
             * Process all rotten oranges that existed at the
             * beginning of the current minute.
             *
             * Newly rotten oranges are NOT processed in this loop,
             * because currentLevelSize was captured before processing.
             */
            for (int i = 0; i < currentLevelSize; i++) {

                Cell current = queue.poll();

                int currentRow = current.row();
                int currentCol = current.col();

                // Explore all four neighboring cells.
                for (int[] direction : DIRECTIONS) {

                    int neighborRow = currentRow + direction[0];
                    int neighborCol = currentCol + direction[1];

                    // Check whether the neighboring cell is inside the grid.
                    boolean isInsideGrid =
                            neighborRow >= 0 &&
                            neighborRow < rows &&
                            neighborCol >= 0 &&
                            neighborCol < cols;

                    if (!isInsideGrid) {
                        continue;
                    }

                    // We can only infect fresh oranges.
                    if (grid[neighborRow][neighborCol] == 1) {

                        /*
                         * Mark the orange as rotten immediately.
                         *
                         * Why immediately?
                         *
                         * Suppose two rotten oranges are adjacent to
                         * the same fresh orange.
                         *
                         * Without marking it immediately, both rotten
                         * oranges could enqueue the same fresh orange.
                         *
                         * Marking it here ensures that it is enqueued once.
                         */
                        grid[neighborRow][neighborCol] = 2;

                        // One less fresh orange remains.
                        freshOrangesRemaining--;

                        // Add the newly rotten orange to the next BFS level.
                        queue.offer(new Cell(neighborRow, neighborCol));

                        // At least one orange became rotten this minute.
                        orangeRottedThisMinute = true;
                    }
                }
            }

            /*
             * Increment time only if at least one fresh orange
             * actually became rotten during this iteration.
             *
             * This avoids counting an unnecessary minute when
             * no additional infection is possible.
             */
            if (orangeRottedThisMinute) {
                minutes++;
            }
        }

        /*
         * PHASE 3: CHECK THE RESULT
         *
         * If freshOrangesRemaining == 0:
         *     Every fresh orange became rotten.
         *
         * Otherwise:
         *     Some fresh oranges could not be reached.
         */
        return freshOrangesRemaining == 0 ? minutes : -1;
    }
}

/*
 * TIME COMPLEXITY: O(m * n)
 *
 * Let:
 *     m = number of rows
 *     n = number of columns
 *
 * 1. Initial grid traversal:
 *    We visit every cell once -> O(m * n).
 *
 * 2. BFS:
 *    Each initially rotten orange is inserted into the queue once.
 *    Each fresh orange is also inserted at most once.
 *
 *    Therefore, at most m * n cells are inserted and removed.
 *
 *    Each cell checks at most 4 neighbors.
 *
 *    BFS complexity -> O(4 * m * n) = O(m * n).
 *
 * Total:
 *     O(m * n) + O(m * n) = O(m * n).
 *
 *
 * SPACE COMPLEXITY: O(m * n)
 *
 * 1. Queue:
 *    In the worst case, the queue can contain O(m * n) cells.
 *
 * 2. Direction array:
 *    Contains exactly 4 directions -> O(1).
 *
 * 3. Fresh counter and minutes:
 *    O(1).
 *
 * Total auxiliary space -> O(m * n).
 *
 *
 * NOTE:
 * The input grid is modified in place. Every newly rotten orange
 * changes from 1 to 2.
 */










































import java.util.ArrayDeque;
import java.util.Queue;

class RottingOrangesBFSTimeStamped {

    /*
     * APPROACH: MULTI-SOURCE BFS WITH EXPLICIT TIME
     *
     * Instead of processing BFS level by level, we store the
     * elapsed time directly in each queue element.
     *
     * Cell(row, col, minute)
     *
     * minute represents the time at which this particular
     * orange became rotten.
     *
     * Initially rotten oranges have minute = 0.
     *
     * A fresh neighbor of an orange infected at minute t
     * becomes rotten at minute t + 1.
     */

    private static final int[][] DIRECTIONS = {
            { -1, 0 },
            { 1, 0 },
            { 0, -1 },
            { 0, 1 }
    };

    // Stores the location and infection time of an orange.
    private record Cell(int row, int col, int minute) {
    }

    public int orangesRotting(int[][] grid) {

        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return 0;
        }

        int rows = grid.length;
        int cols = grid[0].length;

        Queue<Cell> queue = new ArrayDeque<>();

        int freshOrangesRemaining = 0;

        /*
         * PHASE 1: INITIALIZE THE QUEUE
         *
         * Add every initially rotten orange to the queue.
         * Their infection time is 0 because they are already rotten.
         *
         * Also count the fresh oranges.
         */

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {

                if (grid[row][col] == 2) {

                    queue.offer(new Cell(row, col, 0));

                } else if (grid[row][col] == 1) {

                    freshOrangesRemaining++;
                }
            }
        }

        if (freshOrangesRemaining == 0) {
            return 0;
        }

        // Stores the latest infection time encountered.
        int maxMinutes = 0;

        /*
         * PHASE 2: BFS
         *
         * Unlike the previous implementation, we do not need
         * to capture queue.size() or explicitly process levels.
         *
         * Each queue element already contains its infection time.
         */

        while (!queue.isEmpty()) {

            // Retrieve the next rotten orange.
            Cell current = queue.poll();

            int currentRow = current.row();
            int currentCol = current.col();
            int currentMinute = current.minute();

            // Explore all four neighboring cells.
            for (int[] direction : DIRECTIONS) {

                int neighborRow = currentRow + direction[0];
                int neighborCol = currentCol + direction[1];

                // Ignore neighbors outside the grid.
                boolean isInsideGrid =
                        neighborRow >= 0 &&
                        neighborRow < rows &&
                        neighborCol >= 0 &&
                        neighborCol < cols;

                if (!isInsideGrid) {
                    continue;
                }

                // Only fresh oranges can become rotten.
                if (grid[neighborRow][neighborCol] == 1) {

                    // Mark immediately to avoid duplicate processing.
                    grid[neighborRow][neighborCol] = 2;

                    freshOrangesRemaining--;

                    /*
                     * The current orange became rotten at currentMinute.
                     *
                     * Therefore, its fresh neighbor becomes rotten
                     * one minute later.
                     */
                    int neighborInfectionMinute = currentMinute + 1;

                    // Update the maximum infection time.
                    maxMinutes = Math.max(maxMinutes, neighborInfectionMinute);

                    // Enqueue the newly rotten orange with its infection time.
                    queue.offer(new Cell(
                            neighborRow,
                            neighborCol,
                            neighborInfectionMinute
                    ));
                }
            }
        }

        /*
         * If all fresh oranges became rotten, return the maximum
         * infection time.
         *
         * Otherwise, some fresh oranges are unreachable.
         */
        return freshOrangesRemaining == 0 ? maxMinutes : -1;
    }
}

/*
 * TIME COMPLEXITY: O(m * n)
 *
 * Initial traversal:
 *     O(m * n)
 *
 * BFS:
 *     Every cell is inserted into the queue at most once.
 *     Every cell checks at most 4 neighbors.
 *
 *     O(4 * m * n) = O(m * n)
 *
 * Total: O(m * n).
 *
 *
 * SPACE COMPLEXITY: O(m * n)
 *
 * Queue can contain at most O(m * n) cells.
 *
 * Each queue element stores row, column and infection time.
 *
 * Total auxiliary space: O(m * n).
 *
 *
 * NOTE:
 * The grid is modified in place.
 */








































import java.util.ArrayList;
import java.util.List;

class RottingOrangesGridSimulation {

    /*
     * APPROACH: MINUTE-BY-MINUTE GRID SIMULATION
     *
     * Instead of BFS, scan the entire grid during every minute.
     *
     * During each scan:
     *
     * 1. Find all currently rotten oranges (value 2).
     * 2. Check their four neighbors.
     * 3. Collect all adjacent fresh oranges.
     * 4. After completing the entire scan, mark collected oranges rotten.
     *
     *
     * IMPORTANT: WHY DO WE NEED A TEMPORARY VALUE?
     *
     * Suppose we immediately change a fresh orange to rotten (2)
     * while scanning the grid.
     *
     * That newly rotten orange might be encountered later in the
     * same grid traversal.
     *
     * It could then infect another fresh orange during the same
     * minute, which violates the problem's rules.
     *
     * Therefore, we use:
     *
     * 3 -> Newly rotten during the current minute.
     *
     * Only cells with value 2 can spread infection.
     *
     * After the entire scan finishes, all value 3 cells are
     * converted into value 2 for the next minute.
     */

    private static final int[][] DIRECTIONS = {
            { -1, 0 },
            { 1, 0 },
            { 0, -1 },
            { 0, 1 }
    };

    private record Cell(int row, int col) {
    }

    public int orangesRotting(int[][] grid) {

        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return 0;
        }

        int rows = grid.length;
        int cols = grid[0].length;

        int freshOrangesRemaining = 0;

        /*
         * PHASE 1: COUNT FRESH ORANGES
         *
         * We do not need a queue because this approach repeatedly
         * scans the entire grid.
         *
         * We only need the total number of fresh oranges remaining.
         */

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {

                if (grid[row][col] == 1) {
                    freshOrangesRemaining++;
                }
            }
        }

        // No fresh oranges means no time is required.
        if (freshOrangesRemaining == 0) {
            return 0;
        }

        int minutes = 0;

        /*
         * PHASE 2: SIMULATE EACH MINUTE
         *
         * Continue while fresh oranges remain.
         *
         * During every iteration, we identify all oranges that
         * become rotten during this particular minute.
         */

        while (freshOrangesRemaining > 0) {

            /*
             * Stores all oranges that become rotten during
             * the current minute.
             *
             * We use a list because we need to postpone changing
             * these oranges into value 2 until the entire scan ends.
             */
            List<Cell> newlyRottenOranges = new ArrayList<>();

            /*
             * Scan the complete grid.
             *
             * IMPORTANT:
             *
             * We only consider cells with value 2.
             *
             * Cells with value 3 are newly rotten oranges from
             * this minute and must NOT spread infection yet.
             */

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {

                    // Only oranges that were already rotten can spread.
                    if (grid[row][col] != 2) {
                        continue;
                    }

                    // Check all four neighbors of the current rotten orange.
                    for (int[] direction : DIRECTIONS) {

                        int neighborRow = row + direction[0];
                        int neighborCol = col + direction[1];

                        // Check grid boundaries.
                        boolean isInsideGrid =
                                neighborRow >= 0 &&
                                neighborRow < rows &&
                                neighborCol >= 0 &&
                                neighborCol < cols;

                        if (!isInsideGrid) {
                            continue;
                        }

                        // Only fresh oranges can be infected.
                        if (grid[neighborRow][neighborCol] == 1) {

                            /*
                             * Mark the fresh orange as 3 immediately.
                             *
                             * WHY?
                             *
                             * A fresh orange might be adjacent to
                             * multiple rotten oranges.
                             *
                             * Without marking it immediately, it could
                             * be added to newlyRottenOranges multiple times.
                             *
                             * Changing it to 3 ensures that:
                             *
                             * 1. It is collected only once.
                             * 2. Other rotten neighbors cannot collect it again.
                             * 3. It cannot spread infection during this minute.
                             */
                            grid[neighborRow][neighborCol] = 3;

                            // Remember this orange for the next minute.
                            newlyRottenOranges.add(
                                    new Cell(neighborRow, neighborCol)
                            );
                        }
                    }
                }
            }

            /*
             * PHASE 3: CHECK WHETHER ANYTHING BECAME ROTTEN
             *
             * If the list is empty, no fresh orange was reachable
             * from the currently rotten oranges.
             *
             * Therefore, infection cannot spread any further.
             */
            if (newlyRottenOranges.isEmpty()) {
                break;
            }

            /*
             * PHASE 4: COMPLETE THE CURRENT MINUTE
             *
             * Now that we have finished scanning the entire grid,
             * convert all newly rotten oranges (3) into rotten (2).
             *
             * They can start spreading infection in the next iteration.
             */

            for (Cell cell : newlyRottenOranges) {

                grid[cell.row()][cell.col()] = 2;

                // Every entry represents one unique fresh orange.
                freshOrangesRemaining--;
            }

            // At least one orange became rotten during this minute.
            minutes++;
        }

        /*
         * PHASE 5: RETURN THE RESULT
         *
         * If no fresh oranges remain, return the elapsed minutes.
         *
         * Otherwise, some fresh oranges could not be reached.
         */
        return freshOrangesRemaining == 0 ? minutes : -1;
    }
}

/*
 * TIME COMPLEXITY: O(m * n * K)
 *
 * Let:
 *     m = number of rows
 *     n = number of columns
 *     K = number of successful infection minutes
 *
 * Initial traversal:
 *     O(m * n)
 *
 * Every minute:
 *
 *     1. Scan all m * n cells.
 *     2. For each rotten cell, inspect at most 4 neighbors.
 *     3. Process the list of newly rotten oranges.
 *
 *     All these operations take O(m * n) time per minute.
 *
 * Therefore:
 *
 *     O(m * n) + O(K * m * n)
 *
 *     = O((K + 1) * m * n)
 *
 * Since every successful minute rots at least one previously fresh
 * orange, K can be at most m * n.
 *
 * Worst-case time complexity:
 *
 *     O((m * n)^2)
 *
 *
 * SPACE COMPLEXITY: O(m * n)
 *
 * newlyRottenOranges can contain at most m * n cells.
 *
 * Direction array uses O(1) space.
 * Counters use O(1) space.
 *
 * Total auxiliary space: O(m * n).
 *
 *
 * NOTE:
 * The grid is modified in place. Temporary value 3 is used internally
 * and is converted to 2 before the method returns.
 */























































class Solution1 {
    public int orangesRotting(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        Queue<int[]> queue = new LinkedList<>();
        int fresh = 0;

        // Count fresh oranges and add all rotten oranges to queue
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 2) {
                    queue.offer(new int[] { i, j });
                } else if (grid[i][j] == 1) {
                    fresh++;
                }
            }
        }

        // If no fresh oranges, return 0
        if (fresh == 0)
            return 0;

        int minutes = 0;
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        // BFS
        while (!queue.isEmpty()) {
            int size = queue.size();
            boolean rotted = false;

            for (int i = 0; i < size; i++) {
                int[] curr = queue.poll();
                int row = curr[0];
                int col = curr[1];

                // Check all 4 directions
                for (int[] dir : dirs) {
                    int newRow = row + dir[0];
                    int newCol = col + dir[1];

                    // If valid fresh orange, rot it
                    if (newRow >= 0 && newRow < m && newCol >= 0 && newCol < n
                            && grid[newRow][newCol] == 1) {
                        grid[newRow][newCol] = 2;
                        queue.offer(new int[] { newRow, newCol });
                        fresh--;
                        rotted = true;
                    }
                }
            }

            // Only increment time if we actually rotted an orange
            if (rotted)
                minutes++;
        }

        // If there are still fresh oranges, return -1
        return fresh == 0 ? minutes : -1;
    }
}
// Time Complexity: O(m * n) - we visit each cell at most once
// Space Complexity: O(m * n) - queue can contain all cells in worst case

class Solution2 {
    public int orangesRotting(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int fresh = 0;

        // Count fresh oranges
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 1)
                    fresh++;
            }
        }

        if (fresh == 0)
            return 0;

        int minutes = 0;
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        // Keep spreading rot until no more changes
        while (true) {
            List<int[]> newRotten = new ArrayList<>();

            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    if (grid[i][j] == 2) {
                        // Check adjacent cells
                        for (int[] dir : dirs) {
                            int ni = i + dir[0];
                            int nj = j + dir[1];
                            if (ni >= 0 && ni < m && nj >= 0 && nj < n
                                    && grid[ni][nj] == 1) {
                                newRotten.add(new int[] { ni, nj });
                            }
                        }
                    }
                }
            }

            // If no new rotten oranges, break
            if (newRotten.isEmpty())
                break;

            // Mark new rotten oranges
            for (int[] pos : newRotten) {
                grid[pos[0]][pos[1]] = 2;
                fresh--;
            }

            minutes++;
        }

        return fresh == 0 ? minutes : -1;
    }
}
// Time Complexity: O(m * n * k) where k is the number of minutes
// Space Complexity: O(m * n) in worst case for newRotten list

class Solution3 {
    public int orangesRotting(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int fresh = 0;

        // Count fresh oranges
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] == 1)
                    fresh++;
            }
        }

        if (fresh == 0)
            return 0;

        int minutes = 0;
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        // Keep spreading rot until no more changes
        while (true) {
            List<int[]> newRotten = new ArrayList<>();

            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    if (grid[i][j] == 2) {
                        // Check adjacent cells
                        for (int[] dir : dirs) {
                            int ni = i + dir[0];
                            int nj = j + dir[1];
                            if (ni >= 0 && ni < m && nj >= 0 && nj < n
                                    && grid[ni][nj] == 1) {
                                newRotten.add(new int[] { ni, nj });
                            }
                        }
                    }
                }
            }

            // If no new rotten oranges, break
            if (newRotten.isEmpty())
                break;

            // Mark new rotten oranges
            for (int[] pos : newRotten) {
                grid[pos[0]][pos[1]] = 2;
                fresh--;
            }

            minutes++;
        }

        return fresh == 0 ? minutes : -1;
    }
}
// Time Complexity: O(m * n * k) where k is the number of minutes
// Space Complexity: O(m * n) in worst case for newRotten list
