import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Stack;

/**
 * Topological Sort using DFS (with Cycle Detection)
 *
 * Topological ordering exists ONLY if the graph is a DAG (Directed Acyclic Graph).
 *
 * DFS Logic:
 * - Do DFS for each node
 * - After visiting all neighbors, push the node into stack
 * - Final answer is reverse of finishing time order
 *
 * Cycle Detection:
 * - We maintain an extra array inPath[] (recursion stack)
 * - If we revisit a node that is currently inPath, we found a cycle.
 *
 * Time Complexity: O(V + E)
 * Space Complexity: O(V + E)
 */
class TopologicalSortDFS2 {

    public List<Integer> topoSort(int V, List<List<Integer>> adjList) {

        boolean[] visited = new boolean[V];

        // inPath[node] = true means node is currently in recursion stack
        boolean[] inPath = new boolean[V];

        // Using deque as stack (better than java.util.Stack)
        Deque<Integer> stack = new ArrayDeque<>();

        for (int node = 0; node < V; node++) {
            if (!visited[node]) {
                if (dfs(node, adjList, visited, inPath, stack)) {
                    throw new IllegalStateException("Cycle detected! Topological sort not possible.");
                }
            }
        }

        // stack already contains nodes in reverse order, pop to get topo order
        List<Integer> topoOrder = new ArrayList<>();
        while (!stack.isEmpty()) {
            topoOrder.add(stack.pop());
        }

        return topoOrder;
    }

    /**
     * Returns true if a cycle is detected.
     */
    private boolean dfs(int node,
                        List<List<Integer>> adjList,
                        boolean[] visited,
                        boolean[] inPath,
                        Deque<Integer> stack) {

        visited[node] = true;
        inPath[node] = true; // mark node as part of current DFS path

        for (int neighbor : adjList.get(node)) {

            // If neighbor not visited, DFS deeper
            if (!visited[neighbor]) {
                if (dfs(neighbor, adjList, visited, inPath, stack)) {
                    return true; // cycle found below
                }
            }

            // If neighbor is already in recursion path => cycle exists
            else if (inPath[neighbor]) {
                return true;
            }
        }

        // DFS finished for this node, remove from current path
        inPath[node] = false;

        // Push after processing all neighbors (postorder)
        stack.push(node);

        return false;
    }
}

/*
 * Why do we need inPath[]?
 *
 * visited[] only tells if a node was processed before.
 * But in directed graphs, visiting an already visited node does NOT always mean cycle.
 *
 * A cycle exists only when we reach a node that is still part of the CURRENT DFS recursion path.
 * That is why we track inPath[] (recursion stack).
 */











































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Topological Sort using DFS with Cycle Detection.
 *
 * A topological ordering is possible ONLY when the directed graph
 * is a Directed Acyclic Graph (DAG).
 *
 * ------------------------------------------------------------
 * CORE IDEA
 * ------------------------------------------------------------
 *
 * 1. Perform DFS from every unvisited node.
 *
 * 2. Explore all outgoing neighbors before processing the current node.
 *
 * 3. Once all neighbors are processed, push the current node onto
 *    the stack.
 *
 * 4. Finally, pop all nodes from the stack to obtain the topological
 *    ordering.
 *
 * WHY DOES THIS WORK?
 *
 * Consider an edge:
 *
 *     u ---> v
 *
 * DFS visits v before finishing u.
 *
 * Therefore:
 *     v is pushed onto the stack before u.
 *
 * When we pop the stack, u appears before v.
 *
 * This satisfies the topological ordering requirement:
 *     u must appear before v.
 *
 * ------------------------------------------------------------
 * CYCLE DETECTION
 * ------------------------------------------------------------
 *
 * We use a three-state array:
 *
 * state[node] = 0 --> UNVISITED
 * state[node] = 1 --> VISITING (currently in recursion path)
 * state[node] = 2 --> PROCESSED (DFS completely finished)
 *
 * A cycle exists when we encounter a neighbor whose state is 1.
 *
 * Why?
 *
 * Because that neighbor is already part of the current DFS path.
 * Reaching it again creates a directed cycle.
 *
 * ------------------------------------------------------------
 * COMPLEXITY
 * ------------------------------------------------------------
 *
 * Time Complexity:
 *     O(V + E)
 *
 *     Every vertex is visited at most once.
 *     Every directed edge is explored once.
 *
 * Auxiliary Space Complexity:
 *     O(V)
 *
 *     state array         --> O(V)
 *     DFS recursion stack --> O(V) worst case
 *     result stack        --> O(V)
 *     topological result  --> O(V)
 *
 * Graph storage is not included in auxiliary space:
 *     Adjacency list --> O(V + E)
 */
public class TopologicalSortDFS {

    // Node states used for DFS and cycle detection.
    private static final int UNVISITED = 0;
    private static final int VISITING = 1;
    private static final int PROCESSED = 2;

    /**
     * Returns a valid topological ordering of the directed graph.
     *
     * Throws IllegalStateException if the graph contains a cycle.
     *
     * @param V        Number of vertices (0 to V - 1)
     * @param adjList  Adjacency list representing the directed graph
     * @return         Topological ordering
     */
    public List<Integer> topoSort(int V, List<List<Integer>> adjList) {

        // state[i] tells us the current DFS state of node i.
        //
        // Initially, every node is UNVISITED (0).
        int[] state = new int[V];

        // Deque is preferred over the legacy Stack class.
        //
        // We use it as a stack:
        //     push() --> Insert at the front
        //     pop()  --> Remove from the front
        Deque<Integer> stack = new ArrayDeque<>();

        // A directed graph may contain multiple disconnected components.
        //
        // Therefore, we must start DFS from every unvisited node.
        for (int node = 0; node < V; node++) {

            if (state[node] == UNVISITED) {

                // DFS returns false if a cycle is detected.
                if (!dfs(node, adjList, state, stack)) {

                    throw new IllegalStateException(
                            "Cycle detected! Topological sort is not possible."
                    );
                }
            }
        }

        // At this point, all nodes have been processed.
        //
        // Nodes were pushed after processing all their neighbors.
        // Therefore, popping the stack gives the topological ordering.
        List<Integer> result = new ArrayList<>();

        while (!stack.isEmpty()) {
            result.add(stack.pop());
        }

        return result;
    }

    /**
     * Performs DFS and detects cycles.
     *
     * @return true  --> DFS completed successfully; no cycle found.
     *         false --> A cycle was detected.
     */
    private boolean dfs(
            int node,
            List<List<Integer>> adjList,
            int[] state,
            Deque<Integer> stack) {

        // --------------------------------------------------------
        // STEP 1: Mark the current node as VISITING.
        // --------------------------------------------------------
        //
        // This means the node is currently part of the active
        // DFS recursion path.
        //
        // If we encounter this node again through one of its
        // descendants, we have found a cycle.
        state[node] = VISITING;

        // --------------------------------------------------------
        // STEP 2: Explore all outgoing neighbors.
        // --------------------------------------------------------
        for (int neighbor : adjList.get(node)) {

            // CASE 1: Neighbor is currently in the recursion path.
            //
            // This is a BACK EDGE.
            //
            // Example:
            //
            //     0 ---> 1 ---> 2
            //            ^      |
            //            |______|
            //
            // While processing node 2, we reach node 1.
            // Node 1 is still VISITING, so a cycle exists.
            if (state[neighbor] == VISITING) {
                return false;
            }

            // CASE 2: Neighbor has not been visited yet.
            //
            // Explore it recursively.
            //
            // If a cycle is found anywhere deeper in the DFS,
            // propagate false to the caller.
            if (state[neighbor] == UNVISITED) {

                if (!dfs(neighbor, adjList, state, stack)) {
                    return false;
                }
            }

            // CASE 3: Neighbor is already PROCESSED.
            //
            // No action is required.
            //
            // It has already been completely explored through
            // another DFS path.
            //
            // Reaching a PROCESSED node does NOT indicate a cycle.
        }

        // --------------------------------------------------------
        // STEP 3: Mark current node as PROCESSED.
        // --------------------------------------------------------
        //
        // We reach here only after successfully processing
        // all outgoing neighbors.
        //
        // The node is no longer part of the active recursion path.
        state[node] = PROCESSED;

        // --------------------------------------------------------
        // STEP 4: Push the node onto the stack.
        // --------------------------------------------------------
        //
        // Important:
        //
        // We push the node AFTER processing all its neighbors.
        //
        // This is called DFS postorder processing.
        //
        // For an edge:
        //     u ---> v
        //
        // v is pushed before u.
        //
        // When we pop the stack, u appears before v.
        //
        // Therefore, the final ordering respects the direction
        // of every edge.
        stack.push(node);

        return true;
    }

    // ------------------------------------------------------------
    // Example usage
    // ------------------------------------------------------------
    public static void main(String[] args) {

        int V = 6;

        List<List<Integer>> adjList = new ArrayList<>();

        // Initialize the adjacency list.
        for (int i = 0; i < V; i++) {
            adjList.add(new ArrayList<>());
        }

        /*
         * Example graph:
         *
         *     5 ---> 0
         *     |
         *     v
         *     2 ---> 3 ---> 1
         *
         *     4 ---> 0
         *     |
         *     v
         *     1
         *
         * Directed edges:
         *     5 -> 0
         *     5 -> 2
         *     4 -> 0
         *     4 -> 1
         *     2 -> 3
         *     3 -> 1
         */

        adjList.get(5).add(0);
        adjList.get(5).add(2);

        adjList.get(4).add(0);
        adjList.get(4).add(1);

        adjList.get(2).add(3);

        adjList.get(3).add(1);

        TopologicalSortDFS sorter = new TopologicalSortDFS();

        try {

            List<Integer> result = sorter.topoSort(V, adjList);

            System.out.println("Topological Sort: " + result);

        } catch (IllegalStateException exception) {

            System.out.println(exception.getMessage());
        }
    }
}








































public class TopologicalSortDFS {

    public List<Integer> topoSort(int n, List<List<Integer>> adjList) {
        boolean[] visited = new boolean[n];
        Stack<Integer> stack = new Stack<>();

        // Call DFS for all unvisited nodes (in case of multiple components)
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfs(i, adjList, visited, stack);
            }
        }

        // Reverse stack to get topological order
        List<Integer> result = new ArrayList<>();
        while (!stack.isEmpty()) {
            result.add(stack.pop());
        }
        return result;
    }

    private void dfs(int node, List<List<Integer>> adjList, boolean[] visited, Stack<Integer> stack) {
        visited[node] = true;

        for (int neighbor : adjList.get(node)) {
            if (!visited[neighbor]) {
                dfs(neighbor, adjList, visited, stack);
            }
        }

        // After visiting all neighbors, push node to stack
        stack.push(node);
    }

    // Example usage
    public static void main(String[] args) {
        int n = 6;
        List<List<Integer>> adjList = new ArrayList<>();
        for (int i = 0; i < n; i++)
            adjList.add(new ArrayList<>());

        // Example graph:
        // 5 → 0, 5 → 2
        // 4 → 0, 4 → 1
        // 2 → 3
        // 3 → 1
        adjList.get(5).add(0);
        adjList.get(5).add(2);
        adjList.get(4).add(0);
        adjList.get(4).add(1);
        adjList.get(2).add(3);
        adjList.get(3).add(1);

        TopologicalSortDFS sorter = new TopologicalSortDFS();
        List<Integer> result = sorter.topoSort(n, adjList);
        System.out.println("Topological Sort: " + result);
    }

}

/*
    DFS-Based Topological Sort Algorithm

    1. Create a visited array to track which nodes have been visited.
    2. Use a stack to store the topological sort in reverse order.
    3. For each unvisited node:
       a. Call DFS on the node.
       b. In DFS:
          i.   Mark the node as visited.
          ii.  Recursively visit all unvisited neighbors.
          iii. After all neighbors are visited, push the node onto the stack.
    4. After all nodes are processed:
       - Pop all elements from the stack to get the topological order.

    Note:
    - A node is pushed to the stack only after visiting all its dependencies.
    - This ensures the node appears after its dependencies in the final order.
*/

/*
    Time Complexity: O(V + E)
    - V = number of vertices
    - E = number of edges
    - Reason:
      -> Each node is visited exactly once: O(V)
      -> All edges are explored once via DFS: O(E)
      -> Total: O(V + E)

    Space Complexity: O(V + E)
    - visited array: O(V)
    - recursion stack depth (call stack): O(V) in the worst case
    - output stack: O(V)
    - adjacency list to store the graph: O(E)
    - Total: O(V + E)
*/
