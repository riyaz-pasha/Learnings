import java.util.*;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * BUILD A MATRIX WITH CONDITIONS (LeetCode 2392)
 * ============================================================================
 * 
 * STATEMENT:
 * You are given a positive integer k, and two 2D integer arrays: `rowConditions` 
 * and `colConditions`.
 * - rowConditions[i] = [above_i, below_i] means above_i must appear in a row 
 *   strictly above below_i.
 * - colConditions[i] = [left_i, right_i] means left_i must appear in a column 
 *   strictly to the left of right_i.
 * 
 * Build a k x k matrix containing integers from 1 to k exactly once. The 
 * remaining cells can be 0. Return any valid matrix. If no valid matrix 
 * exists (due to contradictions/cycles), return an empty matrix.
 * 
 * ----------------------------------------------------------------------------
 * RESTATING THE PROBLEM:
 * We need to place the numbers 1 through k in a k x k grid. 
 * Notice that the vertical placement (rows) and horizontal placement (columns) 
 * are completely independent of each other. 
 * - The `rowConditions` only dictate the top-to-bottom order.
 * - The `colConditions` only dictate the left-to-right order.
 * 
 * This is a classic Topological Sort problem! We can perform a topological 
 * sort on the row conditions to determine the exact row index for every number. 
 * We do the same for the column conditions to find the column index. If either 
 * sort detects a cycle (e.g., A must be above B, and B must be above A), it's 
 * impossible, and we return an empty matrix.
 * 
 * ----------------------------------------------------------------------------
 * CLARIFYING QUESTIONS FOR THE INTERVIEWER (4-10):
 * 1. Q: What if a number 1 to k does not appear in any condition?
 *    A: It can be placed in any available row/column. Our Topological Sort naturally 
 *       handles this by assigning it an in-degree of 0.
 * 2. Q: Can there be duplicate conditions (e.g., [1, 2] appears twice)?
 *    A: Yes, we should use a Set for our Adjacency List or safely ignore duplicates 
 *       to avoid artificially inflating in-degrees.
 * 3. Q: Can I place multiple numbers in the same row or column?
 *    A: Yes, but since we are placing exactly 'k' numbers in 'k' distinct rows 
 *       and 'k' distinct columns based on our sorted orders, every number will 
 *       get its own unique row and unique column.
 * 4. Q: What should be returned if k=0?
 *    A: Constraints say k >= 2, so we don't need to worry about k=0.
 * 5. Q: Is there a specific format for the empty matrix?
 *    A: Usually, returning `new int[0][0]` is the standard representation of an 
 *       empty 2D array in Java.
 * 
 * ----------------------------------------------------------------------------
 * HOW TO APPROACH THIS PROBLEM IN INTERVIEWS:
 * 1. Identify the independence: State clearly, "The row conditions and column 
 *    conditions do not affect each other. We can solve for the row order and 
 *    column order independently."
 * 2. Map to Graph Theory: "Both problems are dependency resolution problems, 
 *    which means we need to find a Topological Sort of a Directed Graph."
 * 3. Choose the Algorithm: "I will use Kahn's Algorithm (BFS) because it's 
 *    intuitive, naturally groups independent nodes, and makes cycle detection 
 *    very easy (if the sorted result length < k, there is a cycle)."
 * 4. Matrix Assembly: "Once I have the `rowOrder` and `colOrder` arrays, I 
 *    will map each number 1..k to its index in these arrays, giving me the 
 *    exact (row, col) coordinates to place it in the matrix."
 * 
 * ----------------------------------------------------------------------------
 * COMPLEXITY ANALYSIS:
 * - Time Complexity: O(k^2 + E). 
 *   Building the graphs and running BFS takes O(k + E) where E is the number 
 *   of conditions. Filling the k x k matrix takes O(k^2). 
 *   Total Time = O(k^2 + rowConditions.length + colConditions.length).
 * - Space Complexity: O(k^2 + E). 
 *   The k x k matrix requires O(k^2) space. The adjacency lists require O(k + E) space.
 * 
 * ============================================================================
 */
public class BuildMatrixWithConditions {

    /**
     * Core method to build the matrix.
     */
    public int[][] buildMatrix(int k, int[][] rowConditions, int[][] colConditions) {
        // Step 1: Find the topological order for rows
        int[] rowOrder = topologicalSort(k, rowConditions);
        // If there's a cycle in row conditions, return empty matrix
        if (rowOrder.length == 0) {
            return new int[0][0];
        }

        // Step 2: Find the topological order for columns
        int[] colOrder = topologicalSort(k, colConditions);
        // If there's a cycle in col conditions, return empty matrix
        if (colOrder.length == 0) {
            return new int[0][0];
        }

        // Step 3: Map each number (1 to k) to its assigned row and column index
        // Example: If rowOrder is [3, 1, 2], then number 3 goes to row 0, 1 goes to row 1, etc.
        int[] rowIndexMap = new int[k + 1];
        int[] colIndexMap = new int[k + 1];
        
        for (int i = 0; i < k; i++) {
            rowIndexMap[rowOrder[i]] = i;
            colIndexMap[colOrder[i]] = i;
        }

        // Step 4: Construct the final matrix
        int[][] matrix = new int[k][k];
        for (int num = 1; num <= k; num++) {
            int r = rowIndexMap[num];
            int c = colIndexMap[num];
            matrix[r][c] = num;
        }

        return matrix;
    }

    /**
     * Kahn's Algorithm for Topological Sorting.
     * 
     * @param k The number of nodes (1 to k)
     * @param conditions The directed edges
     * @return An array of length k containing the valid order, or an empty array if a cycle exists.
     */
    private int[] topologicalSort(int k, int[][] conditions) {
        // Use an array of Sets for the Adjacency List to avoid duplicate edges
        List<Set<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= k; i++) {
            adj.add(new HashSet<>());
        }
        
        int[] inDegree = new int[k + 1];
        
        // Build Graph
        for (int[] edge : conditions) {
            int u = edge[0];
            int v = edge[1];
            // Only increment inDegree if this is a new, unique edge
            if (adj.get(u).add(v)) {
                inDegree[v]++;
            }
        }
        
        // Find nodes with 0 in-degree (no prerequisites)
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 1; i <= k; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
            }
        }
        
        int[] order = new int[k];
        int index = 0;
        
        // Process BFS
        while (!queue.isEmpty()) {
            int current = queue.poll();
            order[index++] = current;
            
            // "Remove" the node by reducing the in-degree of its neighbors
            for (int neighbor : adj.get(current)) {
                inDegree[neighbor]--;
                if (inDegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }
        
        // Cycle Detection: If we didn't add exactly k nodes, a cycle trapped some nodes.
        if (index != k) {
            return new int[0];
        }
        
        return order;
    }

    /**
     * ========================================================================
     * MAIN METHOD & TESTING (Using modern Java Records & Streams)
     * ========================================================================
     */
    
    record TestCase(int k, int[][] rowConditions, int[][] colConditions, boolean expectValid, String description) {}

    public static void main(String[] args) {
        BuildMatrixWithConditions solver = new BuildMatrixWithConditions();

        var testCases = List.of(
            new TestCase(
                3, 
                new int[][]{{1, 2}, {3, 2}}, 
                new int[][]{{2, 1}, {3, 2}}, 
                true, 
                "Standard Valid Matrix (Multiple valid topologies possible)"
            ),
            new TestCase(
                3, 
                new int[][]{{1, 2}, {2, 3}, {3, 1}, {2, 3}}, 
                new int[][]{{2, 1}}, 
                false, 
                "Row Conditions Contain a Cycle (1->2->3->1)"
            ),
            new TestCase(
                2, 
                new int[][]{}, 
                new int[][]{}, 
                true, 
                "No Conditions (Any diagonal/placement works)"
            )
        );

        System.out.println("Running test cases for Build a Matrix With Conditions...");
        System.out.println("-".repeat(80));

        IntStream.range(0, testCases.size()).forEach(i -> {
            var tc = testCases.get(i);
            
            int[][] result = solver.buildMatrix(tc.k(), tc.rowConditions(), tc.colConditions());
            
            boolean isValid = result.length > 0;
            boolean passed = isValid == tc.expectValid();
            
            System.out.printf("Test Case %d: %s\n", i + 1, tc.description());
            System.out.printf("Expected Valid? %b | Got Valid? %b\n", tc.expectValid(), isValid);
            System.out.printf("Status: %s\n", passed ? "✅ PASSED" : "❌ FAILED");
            
            if (isValid) {
                System.out.println("Result Matrix:");
                for (int[] row : result) {
                    System.out.println(Arrays.toString(row));
                }
            } else {
                System.out.println("Result Matrix: [] (Empty)");
            }
            System.out.println("-".repeat(80));
        });
    }
}




























































/*
 * LeetCode 2392 - Build a Matrix With Conditions
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given:
 *
 *     k
 *         We need to construct a k x k matrix.
 *
 *     rowConditions
 *         Each condition [above, below] means:
 *
 *             Number 'above' must appear in a row strictly above
 *             the row containing number 'below'.
 *
 *     colConditions
 *         Each condition [left, right] means:
 *
 *             Number 'left' must appear in a column strictly left
 *             of the column containing number 'right'.
 *
 * REQUIREMENTS:
 *
 *     1. Every number from 1 to k must appear exactly once.
 *
 *     2. All other cells must contain 0.
 *
 *     3. All row conditions must be satisfied.
 *
 *     4. All column conditions must be satisfied.
 *
 *     5. If no valid matrix exists, return an empty matrix.
 *
 *
 * CONSTRAINTS:
 *
 *     2 <= k <= 400
 *
 *     1 <= rowConditions.length <= 10,000
 *
 *     1 <= colConditions.length <= 10,000
 *
 *     1 <= condition values <= k
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * We need to place numbers 1, 2, ..., k in a k x k matrix.
 *
 * Every number must appear exactly once.
 *
 * The difficult part is satisfying two independent sets of constraints:
 *
 *     1. Vertical ordering constraints.
 *     2. Horizontal ordering constraints.
 *
 *
 * EXAMPLE 1:
 *
 *     k = 3
 *
 *     rowConditions = [
 *         [1, 2],
 *         [3, 2]
 *     ]
 *
 *     colConditions = [
 *         [2, 1],
 *         [3, 2]
 *     ]
 *
 *
 * ROW CONDITIONS:
 *
 *     [1, 2] means:
 *
 *         Row(1) < Row(2)
 *
 *     [3, 2] means:
 *
 *         Row(3) < Row(2)
 *
 * Therefore, both 1 and 3 must appear above 2.
 *
 * One valid row ordering is:
 *
 *     Row 0 -> 3
 *     Row 1 -> 1
 *     Row 2 -> 2
 *
 * Row positions:
 *
 *     3 -> 0
 *     1 -> 1
 *     2 -> 2
 *
 *
 * COLUMN CONDITIONS:
 *
 *     [2, 1] means:
 *
 *         Col(2) < Col(1)
 *
 *     [3, 2] means:
 *
 *         Col(3) < Col(2)
 *
 * Therefore:
 *
 *     Col(3) < Col(2) < Col(1)
 *
 * One valid column ordering is:
 *
 *     Column 0 -> 3
 *     Column 1 -> 2
 *     Column 2 -> 1
 *
 * Column positions:
 *
 *     3 -> 0
 *     2 -> 1
 *     1 -> 2
 *
 *
 * NOW COMBINE THE TWO POSITION ARRAYS:
 *
 *     Number 1:
 *
 *         Row = 1
 *         Col = 2
 *
 *     Number 2:
 *
 *         Row = 2
 *         Col = 1
 *
 *     Number 3:
 *
 *         Row = 0
 *         Col = 0
 *
 * Final matrix:
 *
 *     [
 *         [3, 0, 0],
 *         [0, 0, 1],
 *         [0, 2, 0]
 *     ]
 *
 * Every row condition is satisfied.
 * Every column condition is satisfied.
 * Every number from 1 to 3 appears exactly once.
 *
 *
 * ========================================================================
 * 2. THE MOST IMPORTANT OBSERVATION
 * ========================================================================
 *
 * ROW CONDITIONS AND COLUMN CONDITIONS ARE INDEPENDENT.
 *
 * This is the key to the entire problem.
 *
 * Think about these two separate questions:
 *
 *     Question 1:
 *
 *         In what order should the numbers appear vertically?
 *
 *     Question 2:
 *
 *         In what order should the numbers appear horizontally?
 *
 * The first question depends ONLY on rowConditions.
 *
 * The second question depends ONLY on colConditions.
 *
 * We can solve these two problems independently.
 *
 *
 * ------------------------------------------------------------------------
 * ROW ORDERING
 * ------------------------------------------------------------------------
 *
 * For every row condition:
 *
 *     [above, below]
 *
 * We create a directed edge:
 *
 *     above -> below
 *
 * Meaning:
 *
 *     above must appear before below.
 *
 * We need an ordering of all numbers that respects every directed edge.
 *
 * This is exactly a TOPOLOGICAL SORT problem.
 *
 *
 * ------------------------------------------------------------------------
 * COLUMN ORDERING
 * ------------------------------------------------------------------------
 *
 * For every column condition:
 *
 *     [left, right]
 *
 * We create a directed edge:
 *
 *     left -> right
 *
 * Meaning:
 *
 *     left must appear before right.
 *
 * Again, this is a TOPOLOGICAL SORT problem.
 *
 *
 * THEREFORE:
 *
 *     1. Topologically sort rowConditions.
 *
 *     2. Topologically sort colConditions.
 *
 *     3. If either topological sort fails, return an empty matrix.
 *
 *     4. Convert both orderings into position arrays.
 *
 *     5. Place each number at its corresponding row and column.
 *
 *
 * ========================================================================
 * 3. WHY TOPOLOGICAL SORT?
 * ========================================================================
 *
 * Consider:
 *
 *     rowConditions = [
 *         [1, 2],
 *         [2, 3]
 *     ]
 *
 * This gives:
 *
 *     1 -> 2 -> 3
 *
 * A valid topological order is:
 *
 *     [1, 2, 3]
 *
 * Now consider:
 *
 *     rowConditions = [
 *         [1, 2],
 *         [2, 3],
 *         [3, 1]
 *     ]
 *
 * This gives:
 *
 *     1 -> 2 -> 3 -> 1
 *
 * This is a directed cycle.
 *
 * The conditions are contradictory:
 *
 *     1 must be above 2.
 *     2 must be above 3.
 *     3 must be above 1.
 *
 * No row ordering can satisfy all three conditions.
 *
 * Therefore, no valid matrix exists.
 *
 * A directed graph has a topological ordering if and only if it is
 * acyclic.
 *
 * Thus:
 *
 *     If either the row graph or the column graph contains a cycle,
 *     return an empty matrix.
 *
 *
 * ========================================================================
 * 4. APPROACH 1: KAHN'S ALGORITHM + POSITION MAPPING
 * ========================================================================
 *
 * RECOMMENDED SOLUTION.
 *
 * We use Kahn's algorithm to perform topological sorting.
 *
 * Kahn's algorithm uses:
 *
 *     1. Adjacency list.
 *     2. Indegree array.
 *     3. Queue.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: BUILD THE ROW GRAPH
 * ------------------------------------------------------------------------
 *
 * Suppose:
 *
 *     k = 4
 *
 *     rowConditions = [
 *         [1, 2],
 *         [1, 3],
 *         [3, 4]
 *     ]
 *
 * Graph:
 *
 *           1
 *          / \
 *         v   v
 *         2   3
 *              \
 *               v
 *               4
 *
 * Adjacency list:
 *
 *     graph[1] = [2, 3]
 *     graph[2] = []
 *     graph[3] = [4]
 *     graph[4] = []
 *
 * Indegrees:
 *
 *     indegree[1] = 0
 *     indegree[2] = 1
 *     indegree[3] = 1
 *     indegree[4] = 1
 *
 * Remember:
 *
 *     indegree[node] =
 *         Number of prerequisites of this node.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: PERFORM KAHN'S ALGORITHM
 * ------------------------------------------------------------------------
 *
 * Initially, every node with indegree 0 enters the queue.
 *
 * Here:
 *
 *     Queue = [1]
 *
 * Process node 1:
 *
 *     Remove its outgoing edges:
 *
 *         1 -> 2
 *         1 -> 3
 *
 *     Decrement their indegrees.
 *
 *     indegree[2] = 0
 *     indegree[3] = 0
 *
 *     Queue = [2, 3]
 *
 * Process node 2:
 *
 *     No outgoing edges.
 *
 *     Queue = [3]
 *
 * Process node 3:
 *
 *     Remove edge:
 *
 *         3 -> 4
 *
 *     indegree[4] = 0
 *
 *     Queue = [4]
 *
 * Process node 4:
 *
 *     No outgoing edges.
 *
 * Final topological order:
 *
 *     [1, 2, 3, 4]
 *
 * This ordering satisfies every row condition.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: DETECT A CYCLE
 * ------------------------------------------------------------------------
 *
 * Suppose:
 *
 *     rowConditions = [
 *         [1, 2],
 *         [2, 3],
 *         [3, 1]
 *     ]
 *
 * Every node has indegree 1.
 *
 * Therefore, the initial queue is empty.
 *
 * Kahn's algorithm cannot process any node.
 *
 * Processed node count:
 *
 *     0
 *
 * Expected node count:
 *
 *     3
 *
 * Since:
 *
 *     processedCount != k
 *
 * A cycle exists.
 *
 * No valid topological ordering is possible.
 *
 * Return an empty matrix.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: DO THE SAME FOR COLUMN CONDITIONS
 * ------------------------------------------------------------------------
 *
 * Build a completely separate graph using colConditions.
 *
 * Perform a separate topological sort.
 *
 * We must not mix row and column edges.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 5: CONVERT ORDERS INTO POSITION ARRAYS
 * ------------------------------------------------------------------------
 *
 * Suppose row topological order is:
 *
 *     [3, 1, 2]
 *
 * This means:
 *
 *     Row 0 contains number 3.
 *     Row 1 contains number 1.
 *     Row 2 contains number 2.
 *
 * We need the reverse mapping:
 *
 *     rowPosition[number] = row index
 *
 * Therefore:
 *
 *     rowPosition[3] = 0
 *     rowPosition[1] = 1
 *     rowPosition[2] = 2
 *
 *
 * Suppose column topological order is:
 *
 *     [3, 2, 1]
 *
 * Then:
 *
 *     colPosition[3] = 0
 *     colPosition[2] = 1
 *     colPosition[1] = 2
 *
 *
 * WHY DO WE NEED POSITION ARRAYS?
 *
 * Because we want to place a number directly at its correct location.
 *
 * For every number:
 *
 *     row = rowPosition[number]
 *
 *     col = colPosition[number]
 *
 *     matrix[row][col] = number
 *
 *
 * ------------------------------------------------------------------------
 * STEP 6: CONSTRUCT THE MATRIX
 * ------------------------------------------------------------------------
 *
 * Initialize:
 *
 *     int[][] matrix = new int[k][k];
 *
 * Java initializes every element to zero.
 *
 * For every number from 1 to k:
 *
 *     matrix[rowPosition[number]][colPosition[number]] = number;
 *
 * That's it.
 *
 *
 * ========================================================================
 * 5. WHY CAN WE TOPOLOGICALLY SORT ROWS AND COLUMNS INDEPENDENTLY?
 * ========================================================================
 *
 * This is an important correctness question.
 *
 * Suppose we have:
 *
 *     Row ordering:
 *
 *         [3, 1, 2]
 *
 *     Column ordering:
 *
 *         [2, 3, 1]
 *
 * These orderings are independent.
 *
 * We assign every number:
 *
 *     Number 3:
 *
 *         Row = 0
 *         Col = 1
 *
 *     Number 1:
 *
 *         Row = 1
 *         Col = 2
 *
 *     Number 2:
 *
 *         Row = 2
 *         Col = 0
 *
 * Matrix:
 *
 *     [
 *         [0, 3, 0],
 *         [0, 0, 1],
 *         [2, 0, 0]
 *     ]
 *
 * Why can we combine them?
 *
 * Because the row ordering only determines the row coordinate.
 *
 * The column ordering only determines the column coordinate.
 *
 * There are no restrictions that couple the row coordinate and
 * column coordinate.
 *
 * ALSO IMPORTANT:
 *
 * Will two numbers ever be placed in the same cell?
 *
 * No.
 *
 * Every number receives a unique row position because a topological
 * ordering contains every number exactly once.
 *
 * Therefore, two different numbers cannot have the same row position.
 *
 * Consequently, two different numbers cannot occupy the same
 * (row, column) cell.
 *
 * Each number gets exactly one position.
 *
 *
 * ========================================================================
 * 6. DRY RUN - EXAMPLE 1
 * ========================================================================
 *
 * Input:
 *
 *     k = 3
 *
 *     rowConditions = [
 *         [1, 2],
 *         [3, 2]
 *     ]
 *
 *     colConditions = [
 *         [2, 1],
 *         [3, 2]
 *     ]
 *
 *
 * ROW GRAPH:
 *
 *     1 -> 2
 *     3 -> 2
 *
 * Indegree:
 *
 *     [not used for node 0]
 *     Node 1 = 0
 *     Node 2 = 2
 *     Node 3 = 0
 *
 * Initial queue:
 *
 *     [1, 3]
 *
 * Process 1:
 *
 *     indegree[2] = 1
 *
 * Process 3:
 *
 *     indegree[2] = 0
 *
 *     Add 2.
 *
 * One valid row order:
 *
 *     [1, 3, 2]
 *
 * Another valid row order:
 *
 *     [3, 1, 2]
 *
 * We will use:
 *
 *     [3, 1, 2]
 *
 *
 * COLUMN GRAPH:
 *
 *     2 -> 1
 *     3 -> 2
 *
 * This gives:
 *
 *     3 -> 2 -> 1
 *
 * Column order:
 *
 *     [3, 2, 1]
 *
 *
 * ROW POSITIONS:
 *
 *     rowPosition[3] = 0
 *     rowPosition[1] = 1
 *     rowPosition[2] = 2
 *
 *
 * COLUMN POSITIONS:
 *
 *     colPosition[3] = 0
 *     colPosition[2] = 1
 *     colPosition[1] = 2
 *
 *
 * PLACE NUMBERS:
 *
 *     Number 1:
 *
 *         matrix[1][2] = 1
 *
 *     Number 2:
 *
 *         matrix[2][1] = 2
 *
 *     Number 3:
 *
 *         matrix[0][0] = 3
 *
 *
 * RESULT:
 *
 *     [
 *         [3, 0, 0],
 *         [0, 0, 1],
 *         [0, 2, 0]
 *     ]
 *
 *
 * ========================================================================
 * 7. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     V = k
 *
 *     Er = Number of row conditions.
 *
 *     Ec = Number of column conditions.
 *
 *
 * BUILD ROW GRAPH:
 *
 *     O(V + Er)
 *
 * TOPOLOGICAL SORT ROW GRAPH:
 *
 *     O(V + Er)
 *
 * BUILD COLUMN GRAPH:
 *
 *     O(V + Ec)
 *
 * TOPOLOGICAL SORT COLUMN GRAPH:
 *
 *     O(V + Ec)
 *
 * CREATE POSITION ARRAYS:
 *
 *     O(V)
 *
 * BUILD MATRIX:
 *
 *     O(V^2)
 *
 * Because the output is a k x k matrix.
 *
 *
 * TOTAL TIME COMPLEXITY:
 *
 *     O(V^2 + Er + Ec)
 *
 * Or:
 *
 *     O(k^2 + rowConditions.length + colConditions.length)
 *
 * Why is O(k^2) unavoidable?
 *
 * Because we must return a k x k matrix, which contains k^2 cells.
 *
 *
 * SPACE COMPLEXITY:
 *
 * Row graph:
 *
 *     O(V + Er)
 *
 * Column graph:
 *
 *     O(V + Ec)
 *
 * Queues and topological order arrays:
 *
 *     O(V)
 *
 * Position arrays:
 *
 *     O(V)
 *
 * Output matrix:
 *
 *     O(V^2)
 *
 * Total including output:
 *
 *     O(V^2 + Er + Ec)
 *
 * Auxiliary space excluding output:
 *
 *     O(V + Er + Ec)
 *
 *
 * ========================================================================
 * 8. APPROACH 2: DFS-BASED TOPOLOGICAL SORT
 * ========================================================================
 *
 * Kahn's algorithm is not the only way to perform topological sorting.
 *
 * We can also use DFS with three states.
 *
 * STATE:
 *
 *     0 = UNVISITED
 *
 *     1 = VISITING
 *
 *     2 = COMPLETED
 *
 *
 * DFS LOGIC:
 *
 *     For every node:
 *
 *         If state == 2:
 *             Already processed successfully.
 *
 *         If state == 1:
 *             We found a back edge.
 *             A directed cycle exists.
 *
 *         Otherwise:
 *
 *             Mark state = 1.
 *
 *             Visit every outgoing neighbor.
 *
 *             Mark state = 2.
 *
 *             Add current node to the ordering.
 *
 *
 * WHY ADD TO THE ORDER AFTER PROCESSING NEIGHBORS?
 *
 * Consider:
 *
 *     1 -> 2 -> 3
 *
 * DFS starts from 1:
 *
 *     Visit 1.
 *     Visit 2.
 *     Visit 3.
 *
 * Node 3 has no outgoing edges.
 *
 * Add 3 to the order.
 *
 * Return to 2.
 *
 * Add 2.
 *
 * Return to 1.
 *
 * Add 1.
 *
 * Result:
 *
 *     [3, 2, 1]
 *
 * This is reverse topological order.
 *
 * Reverse it:
 *
 *     [1, 2, 3]
 *
 * This is the required topological ordering.
 *
 *
 * CYCLE DETECTION:
 *
 * Consider:
 *
 *     1 -> 2 -> 3 -> 1
 *
 * DFS:
 *
 *     1 is VISITING.
 *     2 is VISITING.
 *     3 is VISITING.
 *
 * Node 3 encounters node 1.
 *
 * Node 1 is already VISITING.
 *
 * Therefore, a cycle exists.
 *
 *
 * COMPLEXITY:
 *
 * Time:
 *
 *     O(V + E)
 *
 * Space:
 *
 *     O(V + E)
 *
 * The recursion stack is O(V).
 *
 * Here, k <= 400, so recursion depth is bounded by 400.
 *
 * Recursive DFS is therefore reasonable for this particular problem.
 *
 * Still, Kahn's algorithm is the recommended iterative approach.
 *
 *
 * ========================================================================
 * 9. WHY NOT USE BFS DIRECTLY WITHOUT TOPOLOGICAL SORT?
 * ========================================================================
 *
 * Ordinary BFS finds shortest paths based on the number of edges.
 *
 * Here, we do not need shortest paths.
 *
 * We need a valid ordering that satisfies all dependencies.
 *
 * Topological sorting is designed for exactly this requirement.
 *
 * Kahn's algorithm itself uses a queue, but this is NOT ordinary
 * shortest-path BFS.
 *
 * It is a topological sorting algorithm based on indegrees.
 *
 *
 * ========================================================================
 * 10. WHY NOT USE UNION-FIND?
 * ========================================================================
 *
 * Union-Find can identify connected components and detect cycles
 * in an undirected graph.
 *
 * But our graphs are directed.
 *
 * We need an ordering that respects direction:
 *
 *     u must appear before v.
 *
 * Union-Find does not provide a topological ordering.
 *
 * Therefore, it is not suitable here.
 *
 *
 * ========================================================================
 * 11. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: No row constraints.
 *
 * Every ordering of the numbers is valid for rows.
 *
 * Kahn's algorithm can return any order.
 *
 *
 * CASE 2: No column constraints.
 *
 * Every ordering of the numbers is valid for columns.
 *
 *
 * CASE 3: Row graph contains a cycle.
 *
 * No valid row ordering exists.
 *
 * Return an empty matrix.
 *
 *
 * CASE 4: Column graph contains a cycle.
 *
 * No valid column ordering exists.
 *
 * Return an empty matrix.
 *
 *
 * CASE 5: Both graphs are acyclic.
 *
 * A valid matrix always exists.
 *
 * Independently combine the two topological orders.
 *
 *
 * CASE 6: Multiple valid topological orderings.
 *
 * Any one of them is acceptable.
 *
 * We do not need lexicographically smallest ordering.
 *
 *
 * CASE 7: Multiple conditions between the same pair.
 *
 * Even if duplicate edges are present, Kahn's algorithm remains correct
 * as long as every duplicate edge increments indegree and is later
 * decremented when its source is processed.
 *
 * We do not need to deduplicate the conditions.
 *
 *
 * ========================================================================
 * 12. APPROACH COMPARISON
 * ========================================================================
 *
 * Approach                     Time Complexity
 * ------------------------------------------------------------
 * Kahn's algorithm             O(k^2 + R + C)
 *
 * DFS topological sort         O(k^2 + R + C)
 *
 * Where:
 *
 *     R = Number of row conditions.
 *
 *     C = Number of column conditions.
 *
 * The O(k^2) part comes from allocating the output matrix.
 *
 *
 * RECOMMENDATION:
 *
 *     Use Kahn's algorithm for the LeetCode solution.
 *
 *     Learn DFS-based topological sort as an alternative cycle-detection
 *     and ordering technique.
 *
 *
 * ========================================================================
 * 13. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a problem contains:
 *
 *     - Ordering constraints.
 *     - A must appear before B.
 *     - Prerequisite relationships.
 *     - Multiple independent ordering dimensions.
 *
 * Think:
 *
 *     TOPOLOGICAL SORT.
 *
 * For this problem:
 *
 *     ROW GRAPH:
 *
 *         above -> below
 *
 *     COLUMN GRAPH:
 *
 *         left -> right
 *
 *     Perform two independent topological sorts.
 *
 *     If either one contains a cycle:
 *
 *         Return an empty matrix.
 *
 *     Otherwise:
 *
 *         rowPosition[number] = its position in row order.
 *
 *         colPosition[number] = its position in column order.
 *
 *         matrix[rowPosition[number]][colPosition[number]] = number.
 *
 * COMPLEXITY:
 *
 *     Time:  O(k^2 + R + C)
 *
 *     Space: O(k^2 + R + C), including the output matrix.
 *
 * This is the cleanest and most efficient solution.
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;


class Solution {


    /*
     * =====================================================================
     * APPROACH 1: KAHN'S ALGORITHM
     * =====================================================================
     *
     * RECOMMENDED SOLUTION
     *
     * Time Complexity:
     *
     *     O(k^2 + R + C)
     *
     * Space Complexity:
     *
     *     O(k^2 + R + C), including output.
     *
     * LeetCode method:
     *
     *     buildMatrix(int k, int[][] rowConditions, int[][] colConditions)
     */
    public int[][] buildMatrix(
            int k,
            int[][] rowConditions,
            int[][] colConditions) {


        /*
         * ---------------------------------------------------------------
         * STEP 1: TOPOLOGICALLY SORT THE ROW CONDITIONS
         * ---------------------------------------------------------------
         *
         * For each condition:
         *
         *     [above, below]
         *
         * Add a directed edge:
         *
         *     above -> below
         *
         * This ensures that above appears earlier in the topological
         * ordering than below.
         *
         * The returned array contains numbers in their valid row order.
         *
         * If a cycle exists, the helper returns null.
         */
        int[] rowOrder = topologicalSortUsingKahn(
                k,
                rowConditions
        );


        /*
         * A cycle in the row graph means that no valid row arrangement
         * exists.
         *
         * Therefore, no valid matrix can exist.
         */
        if (rowOrder == null) {

            return new int[0][0];
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: TOPOLOGICALLY SORT THE COLUMN CONDITIONS
         * ---------------------------------------------------------------
         *
         * For each condition:
         *
         *     [left, right]
         *
         * Add a directed edge:
         *
         *     left -> right
         *
         * This ensures that left appears earlier in the column ordering
         * than right.
         */
        int[] colOrder = topologicalSortUsingKahn(
                k,
                colConditions
        );


        /*
         * A cycle in the column graph means no valid column arrangement
         * exists.
         *
         * Return an empty matrix.
         */
        if (colOrder == null) {

            return new int[0][0];
        }


        /*
         * At this point:
         *
         *     rowOrder is valid.
         *
         *     colOrder is valid.
         *
         * Therefore, a valid matrix can be constructed.
         */


        /*
         * ---------------------------------------------------------------
         * STEP 3: BUILD NUMBER -> ROW POSITION MAPPING
         * ---------------------------------------------------------------
         *
         * rowOrder contains numbers in topological order.
         *
         * Example:
         *
         *     rowOrder = [3, 1, 2]
         *
         * This means:
         *
         *     Number 3 belongs in row 0.
         *     Number 1 belongs in row 1.
         *     Number 2 belongs in row 2.
         *
         * We need a direct lookup:
         *
         *     rowPosition[number] = row index
         *
         * Since the numbers are from 1 to k, create an array of size k+1.
         *
         * Index 0 is unused.
         */
        int[] rowPosition = new int[k + 1];


        /*
         * Convert row ordering into direct positions.
         */
        for (int row = 0; row < k; row++) {

            int number = rowOrder[row];

            rowPosition[number] = row;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: BUILD NUMBER -> COLUMN POSITION MAPPING
         * ---------------------------------------------------------------
         *
         * colOrder contains numbers in topological column order.
         *
         * Example:
         *
         *     colOrder = [3, 2, 1]
         *
         * This means:
         *
         *     Number 3 belongs in column 0.
         *     Number 2 belongs in column 1.
         *     Number 1 belongs in column 2.
         *
         * Build:
         *
         *     colPosition[number] = column index
         */
        int[] colPosition = new int[k + 1];


        for (int col = 0; col < k; col++) {

            int number = colOrder[col];

            colPosition[number] = col;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 5: INITIALIZE THE MATRIX
         * ---------------------------------------------------------------
         *
         * Java initializes every element of a new int[][] to zero.
         *
         * So:
         *
         *     new int[k][k]
         *
         * automatically gives us a matrix containing only zeros.
         */
        int[][] matrix = new int[k][k];


        /*
         * ---------------------------------------------------------------
         * STEP 6: PLACE EVERY NUMBER IN ITS CORRECT POSITION
         * ---------------------------------------------------------------
         *
         * For every number:
         *
         *     row = rowPosition[number]
         *
         *     col = colPosition[number]
         *
         *     matrix[row][col] = number
         *
         *
         * EXAMPLE:
         *
         *     rowPosition[3] = 0
         *     colPosition[3] = 0
         *
         *     Therefore:
         *
         *         matrix[0][0] = 3
         *
         *     rowPosition[1] = 1
         *     colPosition[1] = 2
         *
         *     Therefore:
         *
         *         matrix[1][2] = 1
         *
         * Every number gets exactly one cell.
         */
        for (int number = 1; number <= k; number++) {

            int row = rowPosition[number];

            int col = colPosition[number];

            matrix[row][col] = number;
        }


        /*
         * The matrix now satisfies both independent sets of conditions.
         */
        return matrix;
    }


    /*
     * =====================================================================
     * KAHN'S ALGORITHM - REUSABLE HELPER
     * =====================================================================
     *
     * Builds a directed graph from conditions and returns a topological
     * ordering of all nodes.
     *
     *
     * INPUT:
     *
     *     k = Number of nodes.
     *
     *     conditions:
     *
     *         conditions[i] = [u, v]
     *
     *         u must appear before v.
     *
     *
     * OUTPUT:
     *
     *     int[] containing a valid topological order.
     *
     *     null if a cycle exists.
     *
     *
     * Time Complexity:
     *
     *     O(k + conditions.length)
     *
     * Space Complexity:
     *
     *     O(k + conditions.length)
     */
    private int[] topologicalSortUsingKahn(
            int k,
            int[][] conditions) {


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD ADJACENCY LIST
         * ---------------------------------------------------------------
         *
         * Nodes are numbered from 1 to k.
         *
         * Therefore, we create k + 1 adjacency lists.
         *
         * graph[u] contains all nodes that must appear after u.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[k + 1];


        /*
         * Initialize every adjacency list.
         */
        for (int node = 1; node <= k; node++) {

            graph[node] = new ArrayList<>();
        }


        /*
         * indegree[node]:
         *
         * Number of incoming edges.
         *
         * In this problem:
         *
         *     Number of prerequisites of node.
         */
        int[] indegree = new int[k + 1];


        /*
         * Process every ordering constraint.
         */
        for (int[] condition : conditions) {

            int before = condition[0];

            int after = condition[1];


            /*
             * Add directed edge:
             *
             *     before -> after
             *
             * This represents:
             *
             *     before must appear earlier than after.
             */
            graph[before].add(after);


            /*
             * 'after' has one more prerequisite.
             */
            indegree[after]++;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE QUEUE
         * ---------------------------------------------------------------
         *
         * Every node with indegree 0 can appear at the beginning
         * of a topological ordering.
         *
         * Add all such nodes to the queue.
         */
        Queue<Integer> queue = new ArrayDeque<>();


        for (int node = 1; node <= k; node++) {

            if (indegree[node] == 0) {

                queue.offer(node);
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: PERFORM KAHN'S ALGORITHM
         * ---------------------------------------------------------------
         *
         * The topological ordering will be stored in this array.
         *
         * Every node will appear exactly once if the graph is acyclic.
         */
        int[] order = new int[k];

        int orderSize = 0;


        while (!queue.isEmpty()) {

            /*
             * Remove a node whose prerequisites have all been processed.
             */
            int currentNode = queue.poll();


            /*
             * Add it to the topological ordering.
             */
            order[orderSize++] = currentNode;


            /*
             * Remove all outgoing edges:
             *
             *     currentNode -> neighbor
             *
             * This means currentNode has been processed as a prerequisite
             * of neighbor.
             */
            for (int neighbor : graph[currentNode]) {

                /*
                 * One fewer prerequisite remains for neighbor.
                 */
                indegree[neighbor]--;


                /*
                 * If indegree becomes zero:
                 *
                 *     Every prerequisite of neighbor has been processed.
                 *
                 * Therefore, neighbor is ready to enter the ordering.
                 */
                if (indegree[neighbor] == 0) {

                    queue.offer(neighbor);
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: DETECT A CYCLE
         * ---------------------------------------------------------------
         *
         * If every node was processed:
         *
         *     orderSize == k
         *
         * The graph is a DAG and a valid topological ordering exists.
         *
         * If fewer than k nodes were processed:
         *
         *     Some nodes still have positive indegree.
         *
         *     They belong to or depend on a directed cycle.
         *
         *     A valid topological ordering does not exist.
         */
        if (orderSize != k) {

            return null;
        }


        /*
         * Return the valid topological ordering.
         */
        return order;
    }


    /*
     * =====================================================================
     * APPROACH 2: DFS-BASED TOPOLOGICAL SORT
     * =====================================================================
     *
     * Alternative solution.
     *
     * We independently topologically sort:
     *
     *     1. Row conditions.
     *
     *     2. Column conditions.
     *
     * Then construct the matrix using the two position arrays.
     *
     *
     * DFS STATES:
     *
     *     0 = UNVISITED
     *     1 = VISITING
     *     2 = COMPLETED
     *
     *
     * CYCLE DETECTION:
     *
     *     If DFS encounters a node with state 1:
     *
     *         A directed cycle exists.
     *
     *     Return null.
     *
     *
     * POSTORDER:
     *
     *     Add a node after processing all its outgoing neighbors.
     *
     *     Reverse the postorder to obtain topological ordering.
     *
     *
     * Time Complexity:
     *
     *     O(k^2 + R + C)
     *
     * Space Complexity:
     *
     *     O(k^2 + R + C), including output.
     *
     * k <= 400, so recursive depth is bounded by 400.
     */
    public int[][] buildMatrixUsingDfs(
            int k,
            int[][] rowConditions,
            int[][] colConditions) {


        /*
         * Topological ordering of row constraints.
         */
        int[] rowOrder = topologicalSortUsingDfs(
                k,
                rowConditions
        );


        /*
         * A null result indicates a cycle.
         */
        if (rowOrder == null) {

            return new int[0][0];
        }


        /*
         * Topological ordering of column constraints.
         */
        int[] colOrder = topologicalSortUsingDfs(
                k,
                colConditions
        );


        /*
         * A cycle in the column graph also makes the matrix impossible.
         */
        if (colOrder == null) {

            return new int[0][0];
        }


        /*
         * Build number -> row position.
         */
        int[] rowPosition = new int[k + 1];

        for (int row = 0; row < k; row++) {

            rowPosition[rowOrder[row]] = row;
        }


        /*
         * Build number -> column position.
         */
        int[] colPosition = new int[k + 1];

        for (int col = 0; col < k; col++) {

            colPosition[colOrder[col]] = col;
        }


        /*
         * Initialize an all-zero matrix.
         */
        int[][] matrix = new int[k][k];


        /*
         * Place every number at its independently determined row
         * and column.
         */
        for (int number = 1; number <= k; number++) {

            matrix[rowPosition[number]][colPosition[number]] = number;
        }


        return matrix;
    }


    /*
     * =====================================================================
     * DFS TOPOLOGICAL SORT HELPER
     * =====================================================================
     *
     * Returns:
     *
     *     Valid topological order if the graph is acyclic.
     *
     *     null if a cycle exists.
     */
    private int[] topologicalSortUsingDfs(
            int k,
            int[][] conditions) {


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD ADJACENCY LIST
         * ---------------------------------------------------------------
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[k + 1];


        for (int node = 1; node <= k; node++) {

            graph[node] = new ArrayList<>();
        }


        for (int[] condition : conditions) {

            int before = condition[0];

            int after = condition[1];

            graph[before].add(after);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE DFS STATES
         * ---------------------------------------------------------------
         *
         * 0 = UNVISITED
         * 1 = VISITING
         * 2 = COMPLETED
         */
        int[] state = new int[k + 1];


        /*
         * Store nodes in DFS postorder.
         *
         * We reverse this list at the end to get topological order.
         */
        List<Integer> postorder = new ArrayList<>();


        /*
         * ---------------------------------------------------------------
         * STEP 3: START DFS FROM EVERY UNVISITED NODE
         * ---------------------------------------------------------------
         *
         * Some nodes might belong to disconnected components.
         *
         * Therefore, we must try DFS from every node.
         */
        for (int node = 1; node <= k; node++) {

            /*
             * Already visited and completed:
             *
             * No need to traverse it again.
             */
            if (state[node] == 2) {
                continue;
            }


            /*
             * Run DFS.
             *
             * If any DFS call detects a cycle, no topological ordering
             * exists.
             */
            if (!dfsTopologicalSort(
                    node,
                    graph,
                    state,
                    postorder)) {

                return null;
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: REVERSE POSTORDER
         * ---------------------------------------------------------------
         *
         * DFS adds a node after all its outgoing neighbors.
         *
         * This produces reverse topological order.
         *
         * Reverse it to get the actual topological ordering.
         */
        Collections.reverse(postorder);


        /*
         * Convert the list to a primitive int[].
         */
        int[] order = new int[k];

        for (int index = 0; index < k; index++) {

            order[index] = postorder.get(index);
        }


        return order;
    }


    /*
     * Recursive DFS helper.
     *
     * Returns:
     *
     *     true  -> No cycle found in this traversal.
     *
     *     false -> A directed cycle was detected.
     */
    private boolean dfsTopologicalSort(
            int currentNode,
            List<Integer>[] graph,
            int[] state,
            List<Integer> postorder) {


        /*
         * CASE 1:
         *
         * This node is already completed.
         *
         * Its outgoing dependencies have already been processed.
         */
        if (state[currentNode] == 2) {

            return true;
        }


        /*
         * CASE 2:
         *
         * This node is already in the current DFS recursion path.
         *
         * Reaching it again means we found a directed cycle.
         */
        if (state[currentNode] == 1) {

            return false;
        }


        /*
         * Mark current node as VISITING.
         */
        state[currentNode] = 1;


        /*
         * Explore every outgoing neighbor.
         */
        for (int neighbor : graph[currentNode]) {

            /*
             * If any recursive call finds a cycle,
             * propagate failure.
             */
            if (!dfsTopologicalSort(
                    neighbor,
                    graph,
                    state,
                    postorder)) {

                return false;
            }
        }


        /*
         * All outgoing neighbors have been processed.
         *
         * Mark current node as COMPLETED.
         */
        state[currentNode] = 2;


        /*
         * Add current node to postorder.
         *
         * This is done AFTER processing every neighbor.
         */
        postorder.add(currentNode);


        return true;
    }


    /*
     * =====================================================================
     * FINAL APPROACH COMPARISON
     * =====================================================================
     *
     * APPROACH 1:
     *
     *     Kahn's Algorithm
     *
     *     1. Build row graph.
     *     2. Topologically sort row graph.
     *     3. Build column graph.
     *     4. Topologically sort column graph.
     *     5. Build number-to-position arrays.
     *     6. Construct the matrix.
     *
     *     Time:
     *
     *         O(k^2 + R + C)
     *
     *     Space:
     *
     *         O(k^2 + R + C), including output.
     *
     *     Recommended.
     *
     *
     * APPROACH 2:
     *
     *     DFS Topological Sort
     *
     *     Same overall complexity.
     *
     *     Uses three DFS states to detect cycles.
     *
     *     Recursion depth is safe under k <= 400.
     *
     *
     * =====================================================================
     * WHAT TO SAY IN AN INTERVIEW
     * =====================================================================
     *
     * "I can separate the problem into two independent ordering problems.
     *
     *  The row conditions describe a directed dependency graph where
     *  above -> below.
     *
     *  The column conditions describe another directed dependency graph
     *  where left -> right.
     *
     *  I need a valid ordering of every number in both dimensions,
     *  so I perform topological sorting independently on both graphs.
     *
     *  If either graph contains a cycle, no valid matrix can exist.
     *
     *  Otherwise, I convert each topological ordering into a direct
     *  number-to-position mapping.
     *
     *  Finally, for every number x, I place it at:
     *
     *      matrix[rowPosition[x]][colPosition[x]] = x.
     *
     *  This satisfies both sets of constraints because row and column
     *  positions are determined independently.
     *
     *  The overall time complexity is O(k^2 + R + C), including
     *  construction of the output matrix."
     */
}
