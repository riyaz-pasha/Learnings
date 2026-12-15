import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

/*
 * You are given an image represented by an m x n grid of integers image, where
 * image[i][j] represents the pixel value of the image. You are also given three
 * integers sr, sc, and color. Your task is to perform a flood fill on the image
 * starting from the pixel image[sr][sc].
 * 
 * To perform a flood fill:
 * 
 * Begin with the starting pixel and change its color to color.
 * Perform the same process for each pixel that is directly adjacent (pixels
 * that share a side with the original pixel, either horizontally or vertically)
 * and shares the same color as the starting pixel.
 * Keep repeating this process by checking neighboring pixels of the updated
 * pixels and modifying their color if it matches the original color of the
 * starting pixel.
 * The process stops when there are no more adjacent pixels of the original
 * color to update.
 * Return the modified image after performing the flood fill.
 * 
 * Example 1:
 * Input: image = [[1,1,1],[1,1,0],[1,0,1]], sr = 1, sc = 1, color = 2
 * Output: [[2,2,2],[2,2,0],[2,0,1]]
 * Explanation:
 * From the center of the image with position (sr, sc) = (1, 1) (i.e., the red
 * pixel), all pixels connected by a path of the same color as the starting
 * pixel (i.e., the blue pixels) are colored with the new color.
 * 
 * Note the bottom corner is not colored 2, because it is not horizontally or
 * vertically connected to the starting pixel.
 * 
 * Example 2:
 * Input: image = [[0,0,0],[0,0,0]], sr = 0, sc = 0, color = 0
 * Output: [[0,0,0],[0,0,0]]
 * Explanation:
 * The starting pixel is already colored with 0, which is the same as the target
 * color. Therefore, no changes are made to the image.
 */

class FloodFill {

    // 4-directional moves (up, down, right, left)
    private static final int[][] DIRECTIONS = { { -1, 0 }, { 1, 0 }, { 0, 1 }, { 0, -1 } };

    // Simple, immutable position value
    private record Position(int row, int col) {
    }

    /**
     * Performs flood fill on the given image starting from (sr, sc) replacing the
     * connected area of the starting pixel's color with the new color.
     *
     * Returns the modified image (in-place).
     */
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        // Guards
        if (image == null || image.length == 0 || image[0].length == 0)
            return image;
        int rows = image.length;
        int cols = image[0].length;
        if (!inBounds(sr, sc, rows, cols))
            return image;

        int targetColor = image[sr][sc];
        // Nothing to do if the new color equals the target color
        if (targetColor == color)
            return image;

        Queue<Position> queue = new LinkedList<>();
        queue.add(new Position(sr, sc));
        image[sr][sc] = color;

        while (!queue.isEmpty()) {
            Position pos = queue.poll();
            for (int[] d : DIRECTIONS) {
                int nr = pos.row() + d[0];
                int nc = pos.col() + d[1];
                if (inBounds(nr, nc, rows, cols) && image[nr][nc] == targetColor) {
                    image[nr][nc] = color;
                    queue.offer(new Position(nr, nc));
                }
            }
        }

        return image;
    }

    private boolean inBounds(int r, int c, int rows, int cols) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

}

// Solution 1: DFS (Depth-First Search) - Recursive
class Solution {
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int originalColor = image[sr][sc];

        // If the starting pixel is already the target color, no need to proceed
        if (originalColor == color) {
            return image;
        }

        dfs(image, sr, sc, originalColor, color);
        return image;
    }

    private void dfs(int[][] image, int row, int col, int originalColor, int newColor) {
        // Boundary checks and color validation
        if (row < 0 || row >= image.length || col < 0 || col >= image[0].length) {
            return;
        }

        if (image[row][col] != originalColor) {
            return;
        }

        // Change the color
        image[row][col] = newColor;

        // Recursively fill all 4 adjacent cells
        dfs(image, row + 1, col, originalColor, newColor); // Down
        dfs(image, row - 1, col, originalColor, newColor); // Up
        dfs(image, row, col + 1, originalColor, newColor); // Right
        dfs(image, row, col - 1, originalColor, newColor); // Left
    }
}

// Solution 2: BFS (Breadth-First Search) - Iterative using Queue
class Solution2 {
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int originalColor = image[sr][sc];

        if (originalColor == color) {
            return image;
        }

        int m = image.length;
        int n = image[0].length;

        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[] { sr, sc });
        image[sr][sc] = color;

        // Direction vectors for 4 adjacent cells (up, down, left, right)
        int[][] directions = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int row = curr[0];
            int col = curr[1];

            for (int[] dir : directions) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                // Check boundaries and if pixel has original color
                if (newRow >= 0 && newRow < m && newCol >= 0 && newCol < n
                        && image[newRow][newCol] == originalColor) {
                    image[newRow][newCol] = color;
                    queue.offer(new int[] { newRow, newCol });
                }
            }
        }

        return image;
    }
}

// Solution 3: DFS with explicit stack (Iterative)
class Solution3 {
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int originalColor = image[sr][sc];

        if (originalColor == color) {
            return image;
        }

        int m = image.length;
        int n = image[0].length;

        Stack<int[]> stack = new Stack<>();
        stack.push(new int[] { sr, sc });

        int[][] directions = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

        while (!stack.isEmpty()) {
            int[] curr = stack.pop();
            int row = curr[0];
            int col = curr[1];

            // Check if already processed or out of bounds
            if (row < 0 || row >= m || col < 0 || col >= n
                    || image[row][col] != originalColor) {
                continue;
            }

            image[row][col] = color;

            // Add all 4 adjacent cells to stack
            for (int[] dir : directions) {
                stack.push(new int[] { row + dir[0], col + dir[1] });
            }
        }

        return image;
    }
}

// Test class
class FloodFillTest {
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test case 1
        int[][] image1 = { { 1, 1, 1 }, { 1, 1, 0 }, { 1, 0, 1 } };
        int[][] result1 = solution.floodFill(image1, 1, 1, 2);
        System.out.println("Test 1:");
        printImage(result1);
        // Expected: [[2,2,2],[2,2,0],[2,0,1]]

        // Test case 2
        int[][] image2 = { { 0, 0, 0 }, { 0, 0, 0 } };
        int[][] result2 = solution.floodFill(image2, 0, 0, 0);
        System.out.println("\nTest 2:");
        printImage(result2);
        // Expected: [[0,0,0],[0,0,0]]
    }

    private static void printImage(int[][] image) {
        for (int[] row : image) {
            System.out.print("[");
            for (int i = 0; i < row.length; i++) {
                System.out.print(row[i]);
                if (i < row.length - 1)
                    System.out.print(",");
            }
            System.out.println("]");
        }
    }
}

/*
 * Complexity Analysis:
 * 
 * All three solutions:
 * - Time Complexity: O(m × n) where m is number of rows and n is number of
 * columns
 * In worst case, we might need to visit all pixels
 * 
 * - Space Complexity:
 * Solution 1 (Recursive DFS): O(m × n) for recursion stack in worst case
 * Solution 2 (BFS): O(m × n) for the queue in worst case
 * Solution 3 (Iterative DFS): O(m × n) for the stack in worst case
 * 
 * Key Points:
 * 1. Always check if starting pixel already has target color (avoid infinite
 * loop)
 * 2. DFS is more memory efficient in practice for typical images
 * 3. BFS processes pixels level by level
 * 4. All solutions modify the image in-place
 */










































import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;

/*
 * FLOOD FILL
 *
 * Problem:
 *
 * Given an m x n image represented by a grid of integers:
 *
 * image[row][col] represents the color of a pixel.
 *
 * We are given:
 *
 * sr    -> Starting pixel row.
 * sc    -> Starting pixel column.
 * color -> New color to apply.
 *
 * Starting from (sr, sc), change the color of every pixel that:
 *
 * 1. Has the same color as the original starting pixel.
 * 2. Is connected to the starting pixel through 4-directional movement.
 *
 * Valid movements:
 *
 *     Up
 *     Down
 *     Left
 *     Right
 *
 * Return the modified image.
 *
 *
 * CORE PATTERN:
 *
 * Graph Traversal / Connected Component / Flood Fill
 *
 * We can solve this using:
 *
 * 1. Recursive DFS
 * 2. Iterative BFS using Queue
 * 3. Iterative DFS using Stack
 *
 *
 * IMPORTANT CONCEPT:
 *
 * The image itself acts as the visited array.
 *
 * Whenever we process a pixel, we immediately change its color
 * from originalColor to newColor.
 *
 * This ensures that:
 *
 * 1. The same pixel is never processed multiple times.
 * 2. We do not need an additional visited[][] array.
 * 3. We avoid infinite traversal cycles between neighboring pixels.
 *
 *
 * IMPORTANT EDGE CASE:
 *
 * If originalColor == newColor, return immediately.
 *
 * Otherwise, changing a pixel's color would not distinguish it
 * from an unvisited pixel.
 *
 * This is particularly important for recursive DFS, where it
 * could cause infinite recursion.
 *
 *
 * GRID ASSUMPTION:
 *
 * The input is a rectangular, non-empty grid, and valid starting
 * coordinates are normally guaranteed by the problem.
 */


/*
 * --------------------------------------------------------------------------
 * SOLUTION 1: RECURSIVE DFS
 * --------------------------------------------------------------------------
 *
 * INTUITION:
 *
 * Start from the given pixel.
 *
 * 1. Check whether the current pixel is inside the image.
 * 2. Check whether its color matches the original starting color.
 * 3. If both conditions hold, change its color.
 * 4. Recursively explore all four neighboring pixels.
 *
 * The recursive calls continue until we encounter:
 *
 * - A pixel outside the image.
 * - A pixel with a different color.
 * - A pixel that has already been processed.
 *
 *
 * DFS EXPLORATION:
 *
 * For example:
 *
 *     1  1  1
 *     1  1  0
 *     1  0  1
 *
 * Starting pixel = (1, 1)
 * Original color = 1
 * New color      = 2
 *
 * DFS explores the connected component of color 1.
 *
 * Result:
 *
 *     2  2  2
 *     2  2  0
 *     2  0  1
 *
 *
 * IMPORTANT:
 *
 * We change the current pixel's color BEFORE making recursive calls.
 *
 * This acts as the visited marking operation.
 *
 * If we recursively explore neighbors before marking the current
 * pixel, neighboring recursive calls could revisit it.
 */

class FloodFillRecursiveDFS {

    // Four possible movements: up, down, left and right.
    private static final int[][] DIRECTIONS = {
            { -1, 0 },  // Up
            { 1, 0 },   // Down
            { 0, -1 },  // Left
            { 0, 1 }    // Right
    };

    public int[][] floodFill(int[][] image, int sr, int sc, int color) {

        /*
         * Defensive checks.
         *
         * LeetCode guarantees a valid starting position and a
         * non-empty rectangular image.
         *
         * These checks make the implementation safer for general use.
         */
        if (image == null || image.length == 0 || image[0].length == 0) {
            return image;
        }

        int rows = image.length;
        int cols = image[0].length;

        // Validate the starting pixel.
        if (!isInsideImage(sr, sc, rows, cols)) {
            return image;
        }

        /*
         * Capture the original color BEFORE modifying any pixels.
         *
         * Every pixel connected to the starting pixel must have
         * this original color.
         *
         * Do not use image[sr][sc] for subsequent comparisons because
         * the starting pixel will be changed to the new color.
         */
        int originalColor = image[sr][sc];

        /*
         * EDGE CASE:
         *
         * If the original color and new color are identical,
         * there is nothing to change.
         *
         * This check is essential.
         *
         * Without it, the DFS cannot distinguish between visited
         * and unvisited pixels because changing their color would
         * leave them unchanged.
         */
        if (originalColor == color) {
            return image;
        }

        /*
         * Start DFS from the given pixel.
         *
         * DFS modifies the image directly.
         *
         * We do not need to maintain a separate visited[][] array.
         */
        dfs(image, sr, sc, originalColor, color);

        return image;
    }

    private void dfs(
            int[][] image,
            int row,
            int col,
            int originalColor,
            int newColor) {

        int rows = image.length;
        int cols = image[0].length;

        /*
         * BASE CASE 1: BOUNDARY CHECK
         *
         * If the current position is outside the image,
         * there is nothing to process.
         */
        if (!isInsideImage(row, col, rows, cols)) {
            return;
        }

        /*
         * BASE CASE 2: COLOR CHECK
         *
         * If the current pixel does not have the original color,
         * it does not belong to the connected component.
         *
         * This also prevents revisiting already processed pixels,
         * because processed pixels have newColor.
         */
        if (image[row][col] != originalColor) {
            return;
        }

        /*
         * PROCESS CURRENT PIXEL
         *
         * Change its color immediately.
         *
         * This is equivalent to marking the pixel as visited.
         *
         * Any future recursive call reaching this pixel will see
         * newColor instead of originalColor and will return.
         */
        image[row][col] = newColor;

        /*
         * RECURSIVE EXPLORATION
         *
         * Explore all four adjacent pixels.
         *
         * Only valid neighboring pixels with originalColor
         * will actually be processed.
         */

        for (int[] direction : DIRECTIONS) {

            int neighborRow = row + direction[0];
            int neighborCol = col + direction[1];

            dfs(
                    image,
                    neighborRow,
                    neighborCol,
                    originalColor,
                    newColor
            );
        }
    }

    /*
     * Checks whether a pixel coordinate is inside the image.
     */
    private boolean isInsideImage(int row, int col, int rows, int cols) {

        return row >= 0 &&
                row < rows &&
                col >= 0 &&
                col < cols;
    }
}

/*
 * COMPLEXITY ANALYSIS:
 *
 * Let:
 *
 * m = Number of rows.
 * n = Number of columns.
 * K = Number of pixels belonging to the connected component
 *     starting from (sr, sc).
 *
 * TIME COMPLEXITY: O(K)
 *
 * Every pixel in the connected component is processed exactly once.
 *
 * For each processed pixel:
 *     - We perform one color check.
 *     - We explore exactly four directions.
 *
 * Therefore:
 *
 *     O(4 * K) = O(K)
 *
 * In the worst case, every pixel belongs to the same connected component.
 *
 *     K = m * n
 *
 * Worst-case time complexity = O(m * n).
 *
 *
 * AUXILIARY SPACE COMPLEXITY: O(K)
 *
 * Recursive DFS uses the call stack.
 *
 * Every processed pixel can generate a recursive call.
 *
 * In the worst case, the recursion depth can be O(K).
 *
 * Therefore:
 *
 *     Auxiliary space = O(K)
 *
 * Worst-case auxiliary space = O(m * n).
 *
 *
 * IMPORTANT:
 *
 * Recursive DFS can cause StackOverflowError for sufficiently large
 * connected components because Java has a limited thread stack.
 *
 * For large grids, iterative DFS or BFS is generally safer.
 *
 *
 * The image is modified in place.
 * No additional visited[][] array is required.
 */


/*
 * --------------------------------------------------------------------------
 * SOLUTION 2: ITERATIVE BFS USING QUEUE
 * --------------------------------------------------------------------------
 *
 * INTUITION:
 *
 * BFS explores neighboring pixels level by level.
 *
 * We start with the given pixel and add it to a queue.
 *
 * Then:
 *
 * 1. Remove a pixel from the front of the queue.
 * 2. Explore all four neighboring pixels.
 * 3. If a neighbor has the original color:
 *      a. Change its color to the new color.
 *      b. Add it to the queue.
 * 4. Continue until the queue becomes empty.
 *
 *
 * WHY BFS WORKS:
 *
 * We need to visit every pixel connected to the starting pixel.
 *
 * BFS guarantees that we eventually visit every reachable pixel.
 *
 * Unlike shortest-path problems, we are not interested in the
 * distance or the number of BFS levels.
 *
 * We only need to discover the entire connected component.
 *
 *
 * IMPORTANT:
 *
 * Use ArrayDeque instead of LinkedList for queue operations.
 *
 * ArrayDeque provides efficient insertion and removal from both ends.
 *
 * Also, mark pixels as visited when adding them to the queue,
 * not when removing them.
 *
 * This prevents the same pixel from being inserted multiple times
 * by different neighboring pixels.
 */

class FloodFillBFS {

    private static final int[][] DIRECTIONS = {
            { -1, 0 },  // Up
            { 1, 0 },   // Down
            { 0, -1 },  // Left
            { 0, 1 }    // Right
    };

    /*
     * Immutable representation of a pixel position.
     *
     * Java record automatically provides:
     * - Constructor
     * - Accessors
     * - equals()
     * - hashCode()
     * - toString()
     *
     * A record is convenient for storing row and column together.
     */
    private record Pixel(int row, int col) {
    }

    public int[][] floodFill(int[][] image, int sr, int sc, int color) {

        if (image == null || image.length == 0 || image[0].length == 0) {
            return image;
        }

        int rows = image.length;
        int cols = image[0].length;

        // Validate the starting pixel.
        if (!isInsideImage(sr, sc, rows, cols)) {
            return image;
        }

        // Preserve the original color for all subsequent comparisons.
        int originalColor = image[sr][sc];

        /*
         * If originalColor == color, no modification is necessary.
         *
         * This is particularly important for BFS because otherwise
         * neighbors would continue to appear unvisited.
         */
        if (originalColor == color) {
            return image;
        }

        /*
         * QUEUE INITIALIZATION
         *
         * Add the starting pixel to the queue.
         *
         * ArrayDeque is preferred over LinkedList for this use case.
         */
        Queue<Pixel> queue = new ArrayDeque<>();

        queue.offer(new Pixel(sr, sc));

        /*
         * MARK AS VISITED
         *
         * Change the starting pixel's color immediately.
         *
         * This ensures that if another pixel later discovers
         * the starting pixel as a neighbor, it will not be added
         * to the queue again.
         */
        image[sr][sc] = color;

        /*
         * BFS TRAVERSAL
         *
         * Continue until every reachable pixel has been processed.
         */
        while (!queue.isEmpty()) {

            /*
             * Remove the next pixel from the front of the queue.
             *
             * BFS uses FIFO:
             * First In, First Out.
             */
            Pixel currentPixel = queue.poll();

            int currentRow = currentPixel.row();
            int currentCol = currentPixel.col();

            /*
             * Explore all four neighboring pixels.
             */
            for (int[] direction : DIRECTIONS) {

                int neighborRow = currentRow + direction[0];
                int neighborCol = currentCol + direction[1];

                /*
                 * STEP 1: CHECK GRID BOUNDARIES
                 *
                 * Ignore neighbors outside the image.
                 */
                if (!isInsideImage(
                        neighborRow,
                        neighborCol,
                        rows,
                        cols)) {

                    continue;
                }

                /*
                 * STEP 2: CHECK ORIGINAL COLOR
                 *
                 * Only pixels having the original starting color
                 * belong to the connected component.
                 *
                 * Pixels with:
                 * - A different color are not part of this component.
                 * - newColor have already been visited.
                 */
                if (image[neighborRow][neighborCol] != originalColor) {
                    continue;
                }

                /*
                 * STEP 3: MARK AS VISITED
                 *
                 * Change the color BEFORE enqueueing.
                 *
                 * WHY BEFORE ENQUEUEING?
                 *
                 * Consider:
                 *
                 *     1  1
                 *     1  1
                 *
                 * Suppose the starting pixel is (0, 0).
                 *
                 * Both (0, 1) and (1, 0) might discover (1, 1).
                 *
                 * If we mark only when removing from the queue,
                 * both neighbors could enqueue (1, 1).
                 *
                 * By changing its color immediately, the second
                 * neighbor will see that it is already processed.
                 */
                image[neighborRow][neighborCol] = color;

                // Add the newly discovered pixel to the BFS queue.
                queue.offer(new Pixel(neighborRow, neighborCol));
            }
        }

        return image;
    }

    private boolean isInsideImage(int row, int col, int rows, int cols) {

        return row >= 0 &&
                row < rows &&
                col >= 0 &&
                col < cols;
    }
}

/*
 * COMPLEXITY ANALYSIS:
 *
 * Let:
 *
 * m = Number of rows.
 * n = Number of columns.
 * K = Number of pixels belonging to the connected component.
 *
 * TIME COMPLEXITY: O(K)
 *
 * 1. Starting pixel is inserted once.
 * 2. Every other reachable pixel is inserted at most once.
 * 3. Every inserted pixel is removed from the queue exactly once.
 * 4. Every processed pixel checks exactly four neighbors.
 *
 * Therefore:
 *
 *     O(4 * K) = O(K)
 *
 * Worst case:
 *
 *     K = m * n
 *
 * Time complexity = O(m * n).
 *
 *
 * AUXILIARY SPACE COMPLEXITY: O(K)
 *
 * The queue stores discovered pixels that are waiting to be processed.
 *
 * In the worst case, the queue can contain O(K) pixels.
 *
 * Therefore:
 *
 *     Auxiliary space = O(K)
 *
 * Worst-case auxiliary space = O(m * n).
 *
 *
 * The image is modified in place.
 * No additional visited[][] array is required.
 */


/*
 * --------------------------------------------------------------------------
 * SOLUTION 3: ITERATIVE DFS USING STACK
 * --------------------------------------------------------------------------
 *
 * INTUITION:
 *
 * This approach performs DFS without recursion.
 *
 * Instead of relying on the Java call stack, we explicitly maintain
 * our own stack using ArrayDeque.
 *
 * Process:
 *
 * 1. Push the starting pixel onto the stack.
 * 2. Mark it as visited by changing its color.
 * 3. Pop a pixel from the stack.
 * 4. Explore all four neighboring pixels.
 * 5. For every valid neighbor:
 *      a. Change its color to newColor.
 *      b. Push it onto the stack.
 * 6. Repeat until the stack is empty.
 *
 *
 * WHY USE ARRAYDEQUE INSTEAD OF STACK?
 *
 * java.util.Stack is a legacy class that extends Vector.
 *
 * ArrayDeque provides efficient stack operations:
 *
 * push() -> Insert at the top.
 * pop()  -> Remove from the top.
 * peek() -> View the top element.
 *
 * Therefore, ArrayDeque is generally preferred for implementing
 * a stack in modern Java.
 *
 *
 * IMPORTANT:
 *
 * Just like BFS, we mark pixels as visited when pushing them
 * onto the stack.
 *
 * This prevents duplicate insertion.
 *
 *
 * DFS VS BFS:
 *
 * DFS:
 *     Uses LIFO (Last In, First Out).
 *
 * BFS:
 *     Uses FIFO (First In, First Out).
 *
 * Both visit the same connected component.
 * The traversal order is different.
 */

class FloodFillIterativeDFS {

    private static final int[][] DIRECTIONS = {
            { -1, 0 },  // Up
            { 1, 0 },   // Down
            { 0, -1 },  // Left
            { 0, 1 }    // Right
    };

    private record Pixel(int row, int col) {
    }

    public int[][] floodFill(int[][] image, int sr, int sc, int color) {

        if (image == null || image.length == 0 || image[0].length == 0) {
            return image;
        }

        int rows = image.length;
        int cols = image[0].length;

        // Validate the starting pixel.
        if (!isInsideImage(sr, sc, rows, cols)) {
            return image;
        }

        // Capture the original starting pixel color.
        int originalColor = image[sr][sc];

        // Nothing to do if the starting pixel already has the new color.
        if (originalColor == color) {
            return image;
        }

        /*
         * STACK INITIALIZATION
         *
         * ArrayDeque implements Deque and supports efficient
         * stack operations.
         *
         * We use:
         * push() -> Add an element to the top.
         * pop()  -> Remove an element from the top.
         */
        Deque<Pixel> stack = new ArrayDeque<>();

        // Push the starting pixel onto the stack.
        stack.push(new Pixel(sr, sc));

        /*
         * MARK STARTING PIXEL AS VISITED
         *
         * Marking it now prevents another neighboring pixel
         * from pushing it onto the stack again.
         */
        image[sr][sc] = color;

        /*
         * ITERATIVE DFS
         *
         * Continue until every discovered pixel has been processed.
         */
        while (!stack.isEmpty()) {

            /*
             * Remove the most recently inserted pixel.
             *
             * This gives us DFS behavior (LIFO).
             */
            Pixel currentPixel = stack.pop();

            int currentRow = currentPixel.row();
            int currentCol = currentPixel.col();

            // Explore all four adjacent pixels.
            for (int[] direction : DIRECTIONS) {

                int neighborRow = currentRow + direction[0];
                int neighborCol = currentCol + direction[1];

                /*
                 * STEP 1: CHECK BOUNDARIES
                 *
                 * Ignore positions outside the image.
                 */
                if (!isInsideImage(
                        neighborRow,
                        neighborCol,
                        rows,
                        cols)) {

                    continue;
                }

                /*
                 * STEP 2: CHECK ORIGINAL COLOR
                 *
                 * We only process pixels that match the original
                 * starting color.
                 *
                 * If the color is different, the pixel does not
                 * belong to this connected component.
                 *
                 * If the color is newColor, the pixel has already
                 * been visited.
                 */
                if (image[neighborRow][neighborCol] != originalColor) {
                    continue;
                }

                /*
                 * STEP 3: MARK AS VISITED
                 *
                 * Change the pixel's color immediately.
                 *
                 * This is important because another neighboring
                 * pixel might also discover this same pixel.
                 *
                 * Marking before pushing guarantees that each
                 * pixel is pushed onto the stack at most once.
                 */
                image[neighborRow][neighborCol] = color;

                /*
                 * STEP 4: PUSH ONTO STACK
                 *
                 * The neighboring pixel will be processed later.
                 */
                stack.push(new Pixel(neighborRow, neighborCol));
            }
        }

        return image;
    }

    private boolean isInsideImage(int row, int col, int rows, int cols) {

        return row >= 0 &&
                row < rows &&
                col >= 0 &&
                col < cols;
    }
}

/*
 * COMPLEXITY ANALYSIS:
 *
 * Let:
 *
 * m = Number of rows.
 * n = Number of columns.
 * K = Number of pixels belonging to the connected component.
 *
 *
 * TIME COMPLEXITY: O(K)
 *
 * Every pixel in the connected component:
 *
 * 1. Is pushed onto the stack at most once.
 * 2. Is popped from the stack exactly once.
 * 3. Checks four neighboring positions.
 *
 * Therefore:
 *
 *     O(4 * K) = O(K)
 *
 * Worst case:
 *
 *     K = m * n
 *
 * Time complexity = O(m * n).
 *
 *
 * AUXILIARY SPACE COMPLEXITY: O(K)
 *
 * The stack can contain at most O(K) discovered pixels.
 *
 * Therefore:
 *
 *     Auxiliary space = O(K)
 *
 * Worst-case auxiliary space = O(m * n).
 *
 *
 * The image is modified in place.
 * No additional visited[][] array is required.
 */


/*
 * --------------------------------------------------------------------------
 * TEST CLASS
 * --------------------------------------------------------------------------
 *
 * Example 1:
 *
 * Input:
 *     image = [
 *         [1, 1, 1],
 *         [1, 1, 0],
 *         [1, 0, 1]
 *     ]
 *
 *     sr = 1
 *     sc = 1
 *     color = 2
 *
 * Expected:
 *     [
 *         [2, 2, 2],
 *         [2, 2, 0],
 *         [2, 0, 1]
 *     ]
 *
 *
 * Example 2:
 *
 * Input:
 *     image = [
 *         [0, 0, 0],
 *         [0, 0, 0]
 *     ]
 *
 *     sr = 0
 *     sc = 0
 *     color = 0
 *
 * Expected:
 *     [
 *         [0, 0, 0],
 *         [0, 0, 0]
 *     ]
 *
 *
 * IMPORTANT:
 *
 * Each implementation modifies its input image in place.
 * Therefore, use separate copies of the original image when
 * testing multiple implementations.
 */

class FloodFillTest {

    public static void main(String[] args) {

        FloodFillRecursiveDFS recursiveDFS = new FloodFillRecursiveDFS();
        FloodFillBFS bfs = new FloodFillBFS();
        FloodFillIterativeDFS iterativeDFS = new FloodFillIterativeDFS();

        // ------------------------------------------------------------
        // TEST 1: Normal flood fill
        // ------------------------------------------------------------

        int[][] originalImage1 = {
                { 1, 1, 1 },
                { 1, 1, 0 },
                { 1, 0, 1 }
        };

        int[][] recursiveImage1 = copyImage(originalImage1);
        int[][] bfsImage1 = copyImage(originalImage1);
        int[][] iterativeImage1 = copyImage(originalImage1);

        int[][] expectedImage1 = {
                { 2, 2, 2 },
                { 2, 2, 0 },
                { 2, 0, 1 }
        };

        printResult(
                "Test 1 - Recursive DFS",
                recursiveDFS.floodFill(recursiveImage1, 1, 1, 2),
                expectedImage1
        );

        printResult(
                "Test 1 - BFS",
                bfs.floodFill(bfsImage1, 1, 1, 2),
                expectedImage1
        );

        printResult(
                "Test 1 - Iterative DFS",
                iterativeDFS.floodFill(iterativeImage1, 1, 1, 2),
                expectedImage1
        );

        // ------------------------------------------------------------
        // TEST 2: Original color equals new color
        // ------------------------------------------------------------

        int[][] originalImage2 = {
                { 0, 0, 0 },
                { 0, 0, 0 }
        };

        int[][] expectedImage2 = {
                { 0, 0, 0 },
                { 0, 0, 0 }
        };

        printResult(
                "Test 2 - Same color",
                bfs.floodFill(copyImage(originalImage2), 0, 0, 0),
                expectedImage2
        );

        // ------------------------------------------------------------
        // TEST 3: Only the starting pixel belongs to the component
        // ------------------------------------------------------------

        int[][] originalImage3 = {
                { 1, 2, 3 },
                { 4, 1, 5 },
                { 6, 7, 8 }
        };

        int[][] expectedImage3 = {
                { 1, 2, 3 },
                { 4, 9, 5 },
                { 6, 7, 8 }
        };

        printResult(
                "Test 3 - Isolated starting pixel",
                bfs.floodFill(copyImage(originalImage3), 1, 1, 9),
                expectedImage3
        );

        // ------------------------------------------------------------
        // TEST 4: Entire image has the same color
        // ------------------------------------------------------------

        int[][] originalImage4 = {
                { 1, 1, 1 },
                { 1, 1, 1 },
                { 1, 1, 1 }
        };

        int[][] expectedImage4 = {
                { 5, 5, 5 },
                { 5, 5, 5 },
                { 5, 5, 5 }
        };

        printResult(
                "Test 4 - Entire image",
                iterativeDFS.floodFill(copyImage(originalImage4), 0, 0, 5),
                expectedImage4
        );
    }

    /*
     * Creates a deep copy of a 2D image.
     *
     * We need separate copies because all flood-fill implementations
     * modify their input arrays in place.
     */
    private static int[][] copyImage(int[][] image) {

        int rows = image.length;
        int cols = image[0].length;

        int[][] copy = new int[rows][cols];

        for (int row = 0; row < rows; row++) {
            System.arraycopy(image[row], 0, copy[row], 0, cols);
        }

        return copy;
    }

    private static void printResult(
            String testName,
            int[][] actual,
            int[][] expected) {

        System.out.println("\n" + testName);

        printImage(actual);

        System.out.println(
                "Passed: " + imagesAreEqual(actual, expected)
        );
    }

    private static boolean imagesAreEqual(int[][] first, int[][] second) {

        if (first.length != second.length) {
            return false;
        }

        for (int row = 0; row < first.length; row++) {

            if (first[row].length != second[row].length) {
                return false;
            }

            for (int col = 0; col < first[row].length; col++) {

                if (first[row][col] != second[row][col]) {
                    return false;
                }
            }
        }

        return true;
    }

    private static void printImage(int[][] image) {

        for (int[] row : image) {

            System.out.print("[");

            for (int col = 0; col < row.length; col++) {

                System.out.print(row[col]);

                if (col < row.length - 1) {
                    System.out.print(", ");
                }
            }

            System.out.println("]");
        }
    }
}


/*
 * --------------------------------------------------------------------------
 * FINAL COMPLEXITY COMPARISON
 * --------------------------------------------------------------------------
 *
 * Let K be the number of pixels in the connected component.
 *
 * | Approach          | Time Complexity | Auxiliary Space |
 * |-------------------|-----------------|-----------------|
 * | Recursive DFS     | O(K)            | O(K)             |
 * | Iterative BFS     | O(K)            | O(K)             |
 * | Iterative DFS     | O(K)            | O(K)             |
 *
 * Since K <= m * n:
 *
 * Worst-case time complexity for all three approaches:
 *     O(m * n)
 *
 * Worst-case auxiliary space for all three approaches:
 *     O(m * n)
 *
 *
 * KEY INTERVIEW TAKEAWAYS:
 *
 * 1. Flood Fill is a connected-component traversal problem.
 *
 * 2. Both DFS and BFS can solve it.
 *
 * 3. The image itself can act as the visited array.
 *
 * 4. Always capture originalColor before modifying the image.
 *
 * 5. Always handle originalColor == newColor.
 *
 * 6. For BFS and iterative DFS, mark a pixel as visited when
 *    inserting it into the queue or stack.
 *
 * 7. Recursive DFS is easy to implement, but can cause
 *    StackOverflowError for large connected components.
 *
 * 8. ArrayDeque is preferable to LinkedList for queues and
 *    preferable to the legacy Stack class for iterative DFS.
 *
 * 9. All three approaches modify the input image in place.
 *
 *
 * RECOMMENDATION:
 *
 * Learn all three, but prioritize:
 *
 * 1. Recursive DFS:
 *    Best for understanding connected-component traversal.
 *
 * 2. Iterative BFS:
 *    Useful when you need level-order traversal or shortest
 *    distances in unweighted graphs.
 *
 * 3. Iterative DFS:
 *    Useful when you want DFS without risking recursive
 *    call-stack overflow.
 */
