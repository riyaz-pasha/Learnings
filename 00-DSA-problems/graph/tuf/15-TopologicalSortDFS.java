import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

class TopologicalSortDFS {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {
        boolean[] visited = new boolean[V];
        Stack<Integer> stack = new Stack<>();

        for (int node = 0; node < V; node++) {
            if (!visited[node]) {
                dfs(adj, visited, stack, node);
            }
        }

        List<Integer> result = new ArrayList<>();
        while (!stack.isEmpty()) {
            result.add(stack.pop());
        }
        return result;
    }

    private void dfs(List<List<Integer>> adj, boolean[] visited, Stack<Integer> stack, int node) {
        visited[node] = true;

        for (int neighbor : adj.get(node)) {
            if (!visited[neighbor]) {
                dfs(adj, visited, stack, neighbor);
            }
        }

        stack.push(node);
    }

}

class TopologicalSortDFS2 {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {
        boolean[] visited = new boolean[V];
        List<Integer> result = new ArrayList<>();

        for (int node = 0; node < V; node++) {
            if (!visited[node]) {
                dfs(adj, visited, result, node);
            }
        }

        Collections.reverse(result); // reverse to get correct topo order
        return result;
    }

    private void dfs(List<List<Integer>> adj, boolean[] visited, List<Integer> result, int node) {
        visited[node] = true;

        for (int neighbor : adj.get(node)) {
            if (!visited[neighbor]) {
                dfs(adj, visited, result, neighbor);
            }
        }

        result.add(node); // add after all dependencies are done
    }
}

class TopologicalSortDFS3 {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {
        boolean[] visited = new boolean[V];
        LinkedList<Integer> result = new LinkedList<>();

        for (int node = 0; node < V; node++) {
            if (!visited[node]) {
                dfs(adj, visited, result, node);
            }
        }

        return result; // already in correct order
    }

    private void dfs(List<List<Integer>> adj, boolean[] visited, LinkedList<Integer> result, int node) {
        visited[node] = true;

        for (int neighbor : adj.get(node)) {
            if (!visited[neighbor]) {
                dfs(adj, visited, result, neighbor);
            }
        }

        result.addFirst(node); // prepend instead of reversing later
    }
}









































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/**
 * TOPOLOGICAL SORT USING DFS
 *
 * A topological ordering of a Directed Acyclic Graph (DAG) is a linear
 * ordering of its vertices such that for every directed edge u -> v,
 * vertex u appears before vertex v.
 *
 * IMPORTANT:
 *
 * 1. Topological sorting is possible ONLY for a Directed Acyclic Graph (DAG).
 * 2. We use visited[] and inPath[] to detect cycles.
 * 3. If a cycle exists, these implementations return an empty list.
 * 4. All implementations handle disconnected components.
 *
 *
 * GRAPH REPRESENTATION:
 *
 *     adj.get(u) contains all outgoing neighbors of vertex u.
 *
 * Let:
 *     V = Number of vertices.
 *     E = Number of directed edges.
 *
 *
 * ---------------------------------------------------------------
 * CYCLE DETECTION: visited[] + inPath[]
 * ---------------------------------------------------------------
 *
 * We maintain two boolean arrays:
 *
 *     visited[]:
 *         Indicates whether a vertex has ever been visited.
 *
 *     inPath[]:
 *         Indicates whether a vertex is currently part of the
 *         active DFS recursion path.
 *
 * Conceptually, these two arrays represent three states:
 *
 *     State 0: NOT_VISITED
 *         visited = false
 *         inPath  = false
 *
 *     State 1: VISITING
 *         visited = true
 *         inPath  = true
 *
 *     State 2: PROCESSED
 *         visited = true
 *         inPath  = false
 *
 *
 * CYCLE DETECTION RULE:
 *
 *     If we encounter a neighbor that is already in the current
 *     DFS recursion path, we have found a back edge.
 *
 *     A back edge indicates a directed cycle.
 *
 *     if (inPath[neighbor]) {
 *         return false;
 *     }
 *
 *
 * WHY NOT JUST USE visited[]?
 *
 *     A visited node might be:
 *
 *         1. Currently being explored.
 *         2. Completely processed in an earlier DFS traversal.
 *
 *     These two situations must be distinguished.
 *
 *     An edge to a currently exploring node indicates a cycle.
 *     An edge to a completely processed node does not.
 *
 *
 * ---------------------------------------------------------------
 * TOPOLOGICAL ORDERING: DFS FINISHING ORDER
 * ---------------------------------------------------------------
 *
 * Consider:
 *
 *       0 -----> 1 -----> 2
 *
 * DFS starts at node 0:
 *
 *       dfs(0)
 *           |
 *           v
 *       dfs(1)
 *           |
 *           v
 *       dfs(2)
 *
 * DFS finishes in this order:
 *
 *       2, 1, 0
 *
 * But the required topological order is:
 *
 *       0, 1, 2
 *
 * Therefore, we need to reverse the DFS finishing order.
 *
 * The three implementations below achieve this differently:
 *
 *     1. Stack:
 *         Push nodes after DFS completion and pop them afterward.
 *
 *     2. ArrayList:
 *         Append nodes after DFS completion and reverse the list.
 *
 *     3. LinkedList:
 *         Insert completed nodes at the beginning using addFirst().
 */


/*
 * ================================================================
 * APPROACH 1: DFS + VISITED + INPATH + STACK
 * ================================================================
 *
 * STRATEGY:
 *
 *     1. Start DFS from every unvisited vertex.
 *
 *     2. Mark the current node as visited and add it to inPath[].
 *
 *     3. Explore all outgoing neighbors.
 *
 *     4. If a neighbor is already inPath[], a cycle exists.
 *
 *     5. After successfully processing all neighbors:
 *            - Remove the current node from inPath[].
 *            - Push the current node onto the stack.
 *
 *     6. Once DFS completes for all vertices, pop all elements
 *        from the stack to obtain the topological ordering.
 *
 *
 * EXAMPLE:
 *
 *     Graph:
 *
 *         0 -----> 1 -----> 2
 *
 *     DFS completion:
 *
 *         push(2)
 *         push(1)
 *         push(0)
 *
 *     Stack (top to bottom):
 *
 *         0
 *         1
 *         2
 *
 *     Pop order:
 *
 *         0, 1, 2
 *
 *
 * TIME COMPLEXITY:
 *
 *     1. Initializing visited[] and inPath[]:
 *            O(V)
 *
 *     2. DFS traversal:
 *            Every vertex is visited exactly once.
 *            Every directed edge is examined exactly once.
 *            O(V + E)
 *
 *     3. Pushing vertices onto the stack:
 *            O(V)
 *
 *     4. Popping vertices from the stack:
 *            O(V)
 *
 *     Overall:
 *            O(V) + O(V) + O(V + E) + O(V)
 *            = O(V + E)
 *
 *     Cycle detection does not introduce additional asymptotic
 *     traversal time because the inPath[] check takes O(1).
 *
 *
 * SPACE COMPLEXITY:
 *
 *     1. visited[]:
 *            O(V)
 *
 *     2. inPath[]:
 *            O(V)
 *
 *     3. Stack:
 *            At most V vertices.
 *            O(V)
 *
 *     4. Recursive DFS call stack:
 *            Worst case O(V).
 *
 *     Total auxiliary space:
 *            O(V)
 *
 *     The input adjacency list is not included.
 */
class TopologicalSortDFSStack {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {

        boolean[] visited = new boolean[V];

        // Tracks vertices currently present in the DFS recursion path.
        boolean[] inPath = new boolean[V];

        // Stores vertices in reverse DFS finishing order.
        Deque<Integer> stack = new ArrayDeque<>();

        /*
         * We must consider every vertex because the graph might
         * contain disconnected components.
         */
        for (int node = 0; node < V; node++) {

            if (!visited[node]) {

                // If DFS returns false, a cycle exists.
                if (!dfs(adj, visited, inPath, stack, node)) {

                    // Topological ordering is impossible.
                    return new ArrayList<>();
                }
            }
        }

        // Reverse DFS finishing order by popping the stack.
        List<Integer> result = new ArrayList<>();

        while (!stack.isEmpty()) {
            result.add(stack.pop());
        }

        return result;
    }

    private boolean dfs(
            List<List<Integer>> adj,
            boolean[] visited,
            boolean[] inPath,
            Deque<Integer> stack,
            int node) {

        // Mark current node as visited.
        visited[node] = true;

        // Mark current node as part of the active DFS path.
        inPath[node] = true;

        // Explore all outgoing neighbors.
        for (int neighbor : adj.get(node)) {

            /*
             * CASE 1: CYCLE DETECTED
             *
             * If the neighbor is already in the current DFS path,
             * we have encountered a back edge.
             *
             * Example:
             *
             *     0 -> 1 -> 2
             *     ^         |
             *     |_________|
             *
             * From node 2, we encounter node 0.
             * Since node 0 is still in the DFS recursion path,
             * a directed cycle exists.
             */
            if (inPath[neighbor]) {

                // Unmark current node while unwinding recursion.
                inPath[node] = false;

                return false;
            }

            /*
             * CASE 2: UNVISITED NEIGHBOR
             *
             * Explore the neighbor recursively.
             *
             * If any recursive call detects a cycle, propagate
             * the failure to the caller.
             */
            if (!visited[neighbor]) {

                if (!dfs(adj, visited, inPath, stack, neighbor)) {

                    // Unwind the current DFS path.
                    inPath[node] = false;

                    return false;
                }
            }

            /*
             * CASE 3: ALREADY PROCESSED NEIGHBOR
             *
             * visited[neighbor] == true
             * inPath[neighbor] == false
             *
             * This neighbor belongs to a previously completed DFS path.
             *
             * This is NOT a cycle.
             *
             * No additional processing is required.
             */
        }

        /*
         * All outgoing neighbors have been successfully processed.
         *
         * The current node is no longer part of the active DFS path.
         */
        inPath[node] = false;

        /*
         * Push the node only after all its neighbors are processed.
         *
         * This is the DFS finishing-order property.
         */
        stack.push(node);

        return true;
    }
}


/*
 * ================================================================
 * APPROACH 2: DFS + VISITED + INPATH + ARRAYLIST + REVERSE
 * ================================================================
 *
 * STRATEGY:
 *
 *     This uses exactly the same DFS traversal and cycle detection
 *     as Approach 1.
 *
 *     The only difference is how we store completed vertices.
 *
 *     Instead of pushing onto a stack:
 *
 *         result.add(node);
 *
 *     After completing DFS for every vertex:
 *
 *         Collections.reverse(result);
 *
 *
 * EXAMPLE:
 *
 *     Graph:
 *
 *         0 -----> 1 -----> 2
 *
 *     DFS completion order:
 *
 *         [2, 1, 0]
 *
 *     After reversing:
 *
 *         [0, 1, 2]
 *
 *
 * TIME COMPLEXITY:
 *
 *     1. Initializing visited[] and inPath[]:
 *            O(V)
 *
 *     2. DFS traversal:
 *            O(V + E)
 *
 *     3. Appending every vertex:
 *            O(V) total amortized time.
 *
 *     4. Collections.reverse(result):
 *            O(V)
 *
 *     Overall:
 *            O(V + E)
 *
 *
 * SPACE COMPLEXITY:
 *
 *     1. visited[]:
 *            O(V)
 *
 *     2. inPath[]:
 *            O(V)
 *
 *     3. ArrayList result:
 *            O(V)
 *
 *     4. Recursive DFS call stack:
 *            O(V) worst case.
 *
 *     5. Collections.reverse():
 *            O(1) auxiliary space for ArrayList.
 *
 *     Total auxiliary space:
 *            O(V)
 *
 *
 * DIFFERENCE FROM APPROACH 1:
 *
 *     Approach 1:
 *         Uses a stack to reverse DFS finishing order.
 *
 *     Approach 2:
 *         Uses Collections.reverse() to reverse DFS finishing order.
 *
 *     Both have identical asymptotic complexity.
 */
class TopologicalSortDFSArrayList {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {

        boolean[] visited = new boolean[V];

        // Tracks nodes currently being explored in the DFS path.
        boolean[] inPath = new boolean[V];

        // Stores DFS finishing order.
        List<Integer> result = new ArrayList<>();

        // Handle all disconnected components.
        for (int node = 0; node < V; node++) {

            if (!visited[node]) {

                // Detect cycles during DFS.
                if (!dfs(adj, visited, inPath, result, node)) {

                    // Return an empty list if a cycle is detected.
                    return new ArrayList<>();
                }
            }
        }

        /*
         * DFS completion order is the reverse of topological order.
         *
         * Reverse the entire list to obtain the final ordering.
         */
        Collections.reverse(result);

        return result;
    }

    private boolean dfs(
            List<List<Integer>> adj,
            boolean[] visited,
            boolean[] inPath,
            List<Integer> result,
            int node) {

        visited[node] = true;

        // Current node is now part of the active DFS recursion path.
        inPath[node] = true;

        // Explore all outgoing neighbors.
        for (int neighbor : adj.get(node)) {

            // A neighbor in the current path indicates a cycle.
            if (inPath[neighbor]) {

                inPath[node] = false;

                return false;
            }

            // Recursively process an unvisited neighbor.
            if (!visited[neighbor]) {

                if (!dfs(adj, visited, inPath, result, neighbor)) {

                    // Propagate cycle detection to the caller.
                    inPath[node] = false;

                    return false;
                }
            }

            /*
             * If the neighbor is already visited but is not inPath,
             * it has been completely processed.
             *
             * This is not a cycle.
             */
        }

        // All neighbors have been processed successfully.
        inPath[node] = false;

        /*
         * Add the current node AFTER processing all its neighbors.
         *
         * This produces reverse topological ordering.
         */
        result.add(node);

        return true;
    }
}


/*
 * ================================================================
 * APPROACH 3: DFS + VISITED + INPATH + LINKEDLIST + addFirst()
 * ================================================================
 *
 * STRATEGY:
 *
 *     This approach also uses the same DFS and cycle detection.
 *
 *     However, instead of appending completed vertices at the end,
 *     we insert them at the beginning.
 *
 *         result.addFirst(node);
 *
 *     Since DFS naturally produces reverse topological finishing order,
 *     inserting every completed node at the beginning automatically
 *     builds the correct topological ordering.
 *
 *
 * EXAMPLE:
 *
 *     Graph:
 *
 *         0 -----> 1 -----> 2
 *
 *     DFS completion:
 *
 *         Node 2 completes:
 *
 *             addFirst(2)
 *             Result = [2]
 *
 *         Node 1 completes:
 *
 *             addFirst(1)
 *             Result = [1, 2]
 *
 *         Node 0 completes:
 *
 *             addFirst(0)
 *             Result = [0, 1, 2]
 *
 *     Final result:
 *
 *         [0, 1, 2]
 *
 *     No explicit reversal is required.
 *
 *
 * WHY LINKEDLIST?
 *
 *     LinkedList implements the Deque interface.
 *
 *     addFirst() inserts a node at the beginning in O(1) time.
 *
 *     Repeating this V times takes O(V) total time.
 *
 *     IMPORTANT:
 *
 *     Avoid using:
 *
 *         ArrayList.add(0, node);
 *
 *     Inserting at index 0 in an ArrayList requires shifting
 *     existing elements.
 *
 *     Doing this V times can result in O(V^2) total insertion time.
 *
 *
 * TIME COMPLEXITY:
 *
 *     1. Initializing visited[] and inPath[]:
 *            O(V)
 *
 *     2. DFS traversal:
 *            O(V + E)
 *
 *     3. LinkedList.addFirst():
 *            O(1) per insertion.
 *            V insertions = O(V).
 *
 *     Overall:
 *            O(V + E)
 *
 *
 * SPACE COMPLEXITY:
 *
 *     1. visited[]:
 *            O(V)
 *
 *     2. inPath[]:
 *            O(V)
 *
 *     3. LinkedList result:
 *            O(V)
 *
 *     4. Recursive DFS call stack:
 *            O(V) worst case.
 *
 *     Total auxiliary space:
 *            O(V)
 *
 *     Note:
 *         LinkedList has additional per-node object and reference
 *         overhead compared with ArrayList.
 */
class TopologicalSortDFSLinkedList {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {

        boolean[] visited = new boolean[V];

        // Tracks vertices currently present in the DFS recursion path.
        boolean[] inPath = new boolean[V];

        /*
         * LinkedList supports efficient insertion at the beginning.
         *
         * It implements Deque, which provides addFirst().
         */
        LinkedList<Integer> result = new LinkedList<>();

        // Process all vertices, including disconnected components.
        for (int node = 0; node < V; node++) {

            if (!visited[node]) {

                // Return an empty list when a cycle is detected.
                if (!dfs(adj, visited, inPath, result, node)) {

                    return new ArrayList<>();
                }
            }
        }

        /*
         * No Collections.reverse() is required.
         *
         * addFirst() has already built the result in topological order.
         */
        return result;
    }

    private boolean dfs(
            List<List<Integer>> adj,
            boolean[] visited,
            boolean[] inPath,
            LinkedList<Integer> result,
            int node) {

        visited[node] = true;

        // Mark current node as part of the active DFS recursion path.
        inPath[node] = true;

        // Explore all outgoing neighbors.
        for (int neighbor : adj.get(node)) {

            // Check whether this edge creates a cycle.
            if (inPath[neighbor]) {

                inPath[node] = false;

                return false;
            }

            // Explore unvisited neighbors recursively.
            if (!visited[neighbor]) {

                if (!dfs(adj, visited, inPath, result, neighbor)) {

                    // Propagate cycle detection to the caller.
                    inPath[node] = false;

                    return false;
                }
            }
        }

        // All outgoing neighbors have been processed successfully.
        inPath[node] = false;

        /*
         * Insert the current node at the beginning instead of appending.
         *
         * This automatically reverses DFS finishing order.
         */
        result.addFirst(node);

        return true;
    }
}


/*
 * ================================================================
 * COMPARISON OF ALL THREE IMPLEMENTATIONS
 * ================================================================
 *
 *                     APPROACH 1       APPROACH 2       APPROACH 3
 *
 * Data structure      Stack            ArrayList        LinkedList
 *
 * Insertion           push()           add()            addFirst()
 *
 * Final ordering      pop()            reverse()        Already correct
 *
 * Explicit reverse?   No               Yes              No
 *
 * Cycle detection     Yes              Yes              Yes
 *
 * Time complexity     O(V + E)         O(V + E)         O(V + E)
 *
 * Space complexity    O(V)             O(V)             O(V)
 *
 *
 * ================================================================
 * IMPORTANT INTERVIEW TAKEAWAYS
 * ================================================================
 *
 * 1. WHY DO WE NEED visited[]?
 *
 *    To avoid processing the same vertex multiple times.
 *
 *    Without visited[], DFS might repeatedly traverse the same
 *    vertices, potentially resulting in infinite recursion.
 *
 *
 * 2. WHY DO WE NEED inPath[]?
 *
 *    To distinguish a currently processing vertex from an already
 *    completed vertex.
 *
 *    An edge to a currently processing vertex indicates a cycle.
 *
 *
 * 3. WHY DO WE REMOVE A NODE FROM inPath[]?
 *
 *    Once all outgoing neighbors have been processed, the node's
 *    DFS execution is complete.
 *
 *    Therefore, it should no longer be considered part of the
 *    active recursion path.
 *
 *         inPath[node] = false;
 *
 *
 * 4. WHY DO WE ADD A NODE AFTER PROCESSING ITS NEIGHBORS?
 *
 *    This gives us DFS finishing order.
 *
 *    Reversing the finishing order produces a valid topological
 *    ordering for a DAG.
 *
 *
 * 5. WHY DO WE ITERATE THROUGH ALL VERTICES?
 *
 *    The graph might be disconnected.
 *
 *    Starting DFS only from vertex 0 does not guarantee that
 *    every vertex will be visited.
 *
 *
 * 6. CAN THERE BE MULTIPLE VALID TOPOLOGICAL ORDERINGS?
 *
 *    Yes.
 *
 *    The final ordering depends on:
 *        - The order in which vertices are processed.
 *        - The order of neighbors in each adjacency list.
 *
 *    Different valid topological orderings can exist for the same DAG.
 *
 *
 * 7. WHAT IS THE WORST-CASE DFS RECURSION DEPTH?
 *
 *    O(V).
 *
 *    For example:
 *
 *        0 -> 1 -> 2 -> 3 -> ... -> V-1
 *
 *    This can result in StackOverflowError for very large graphs.
 *
 *    For such graphs, consider iterative DFS or Kahn's algorithm.
 *
 *
 * 8. WHAT IF THE GRAPH CONTAINS A CYCLE?
 *
 *    No topological ordering exists.
 *
 *    These implementations return an empty List.
 *
 *    Note: Returning an empty list is a chosen API convention here.
 *    A different API could return an Optional or throw an exception.
 *
 *
 * 9. IS THIS CYCLE DETECTION VALID FOR UNDIRECTED GRAPHS?
 *
 *    This inPath-based back-edge check is designed for directed graphs.
 *
 *    For undirected graphs, we generally need parent tracking or
 *    a different cycle-detection implementation.
 */














































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/**
 * Topological Sorting using DFS.
 *
 * A topological ordering of a Directed Acyclic Graph (DAG) is a linear
 * ordering of its vertices such that for every directed edge u -> v,
 * vertex u appears before vertex v.
 *
 * IMPORTANT:
 * 1. Topological sorting is possible only for a Directed Acyclic Graph (DAG).
 * 2. These three implementations assume that the input graph is a DAG.
 * 3. They use a simple visited[] array and do not detect cycles.
 *
 * Graph representation:
 *     adj.get(u) contains all the vertices reachable directly from u.
 *
 * Let:
 *     V = Number of vertices.
 *     E = Number of directed edges.
 *
 * Core DFS intuition:
 *
 *     1. Visit a node.
 *     2. Recursively visit all its unvisited neighbors.
 *     3. Add the current node to the result ONLY AFTER all its neighbors
 *        have been processed.
 *
 * Why add the node after processing its neighbors?
 *
 * Consider:
 *
 *       0 ----> 1 ----> 2
 *
 * DFS starts at 0:
 *
 *       dfs(0)
 *           |
 *           v
 *       dfs(1)
 *           |
 *           v
 *       dfs(2)
 *
 * Node 2 has no neighbors, so it gets added first.
 * Then node 1 gets added.
 * Finally, node 0 gets added.
 *
 * DFS finishing order:
 *     2, 1, 0
 *
 * Reversing the finishing order gives:
 *     0, 1, 2
 *
 * Therefore, topological ordering using DFS is based on the reverse
 * order of DFS completion times.
 */
public class TopologicalSortDFSExamples {

    /*
     * ================================================================
     * APPROACH 1: DFS + STACK
     * ================================================================
     *
     * Strategy:
     *
     *     1. Perform DFS from every unvisited vertex.
     *     2. Once all neighbors of a vertex are processed, push that
     *        vertex onto the stack.
     *     3. After DFS completes for every vertex, pop all elements
     *        from the stack.
     *
     * Why does popping the stack give the correct order?
     *
     * Nodes are pushed in DFS finishing order.
     * A stack follows LIFO (Last In, First Out).
     * Therefore, popping reverses the finishing order automatically.
     *
     * Example:
     *
     *     Graph:
     *         0 ---> 1 ---> 2
     *
     *     DFS completion:
     *         push(2)
     *         push(1)
     *         push(0)
     *
     *     Stack (top to bottom):
     *         0
     *         1
     *         2
     *
     *     Pop order:
     *         0, 1, 2
     *
     * Complexity:
     *
     * TIME COMPLEXITY:
     *
     *     1. Initializing visited[]:
     *            O(V)
     *
     *     2. DFS traversal:
     *            Every vertex is visited exactly once.
     *            Every directed edge is examined exactly once
     *            through its source vertex's adjacency list.
     *            Total = O(V + E)
     *
     *     3. Pushing each vertex onto the stack:
     *            O(V)
     *
     *     4. Popping each vertex and adding it to the result:
     *            O(V)
     *
     *     Overall:
     *            O(V) + O(V + E) + O(V) + O(V)
     *            = O(V + E)
     *
     * SPACE COMPLEXITY:
     *
     *     1. visited[]:
     *            O(V)
     *
     *     2. Stack:
     *            At most V vertices can be stored.
     *            O(V)
     *
     *     3. Result:
     *            Contains V vertices.
     *            O(V)
     *
     *     4. Recursive DFS call stack:
     *            In the worst case, the graph can be a chain:
     *            0 -> 1 -> 2 -> ... -> V-1
     *
     *            Maximum recursion depth = V.
     *            O(V)
     *
     *     Overall auxiliary space:
     *            O(V)
     *
     *     Note: The input adjacency list is not included in auxiliary
     *     space complexity.
     */
    static class StackBased {

        public List<Integer> topoSort(int V, List<List<Integer>> adj) {

            // Tracks whether a vertex has already been visited.
            boolean[] visited = new boolean[V];

            // ArrayDeque provides efficient stack operations.
            // push() inserts at the front.
            // pop() removes from the front.
            Deque<Integer> stack = new ArrayDeque<>();

            /*
             * The graph might be disconnected.
             *
             * Therefore, starting DFS only from vertex 0 is insufficient.
             * We iterate through every vertex and initiate DFS whenever
             * we find an unvisited vertex.
             */
            for (int node = 0; node < V; node++) {

                if (!visited[node]) {
                    dfs(adj, visited, stack, node);
                }
            }

            // Pop the stack to obtain reverse DFS finishing order.
            List<Integer> result = new ArrayList<>();

            while (!stack.isEmpty()) {
                result.add(stack.pop());
            }

            return result;
        }

        private void dfs(
                List<List<Integer>> adj,
                boolean[] visited,
                Deque<Integer> stack,
                int node) {

            // Mark the current vertex as visited immediately.
            // This prevents revisiting it through another edge.
            visited[node] = true;

            // Explore all outgoing neighbors.
            for (int neighbor : adj.get(node)) {

                if (!visited[neighbor]) {
                    dfs(adj, visited, stack, neighbor);
                }
            }

            /*
             * IMPORTANT:
             *
             * Push the current node ONLY AFTER processing all neighbors.
             *
             * This means all vertices reachable through the current
             * vertex's outgoing edges have been processed before it.
             *
             * For a DAG, this finishing-order property allows us to
             * obtain a valid topological order by popping the stack.
             */
            stack.push(node);
        }
    }


    /*
     * ================================================================
     * APPROACH 2: DFS + ARRAYLIST + COLLECTIONS.REVERSE()
     * ================================================================
     *
     * Strategy:
     *
     * This approach uses exactly the same DFS traversal as Approach 1.
     *
     * The only difference is how we store the DFS finishing order.
     *
     * Instead of pushing vertices onto a stack:
     *
     *     result.add(node);
     *
     * Once DFS finishes for all vertices, reverse the result:
     *
     *     Collections.reverse(result);
     *
     * Why reverse?
     *
     * DFS naturally produces vertices in reverse topological order
     * when they are appended after processing their neighbors.
     *
     * Example:
     *
     *     Graph:
     *         0 ---> 1 ---> 2
     *
     *     DFS completion order:
     *         [2, 1, 0]
     *
     *     After Collections.reverse():
     *         [0, 1, 2]
     *
     * Complexity:
     *
     * TIME COMPLEXITY:
     *
     *     1. Initializing visited[]:
     *            O(V)
     *
     *     2. DFS traversal:
     *            O(V + E)
     *
     *     3. Adding every vertex to ArrayList:
     *            O(V) total amortized time.
     *
     *     4. Collections.reverse(result):
     *            O(V)
     *            Each element is involved in at most one swap.
     *
     *     Overall:
     *            O(V + E)
     *
     * SPACE COMPLEXITY:
     *
     *     1. visited[]:
     *            O(V)
     *
     *     2. ArrayList result:
     *            O(V)
     *
     *     3. Recursive DFS call stack:
     *            O(V) worst case.
     *
     *     4. Collections.reverse():
     *            O(1) auxiliary space for the ArrayList implementation.
     *
     *     Overall auxiliary space:
     *            O(V)
     *
     * Difference from Approach 1:
     *
     *     Approach 1: Uses a stack to reverse finishing order.
     *     Approach 2: Uses Collections.reverse() to reverse finishing order.
     *
     * Both have the same asymptotic time and space complexities.
     */
    static class ArrayListAndReverse {

        public List<Integer> topoSort(int V, List<List<Integer>> adj) {

            boolean[] visited = new boolean[V];

            // Stores vertices in DFS finishing order.
            List<Integer> result = new ArrayList<>();

            // Handle disconnected components as well.
            for (int node = 0; node < V; node++) {

                if (!visited[node]) {
                    dfs(adj, visited, result, node);
                }
            }

            /*
             * DFS has added vertices in reverse topological order.
             *
             * Reverse the list to obtain the actual topological order.
             *
             * Example:
             *     Before reverse: [2, 1, 0]
             *     After reverse:  [0, 1, 2]
             */
            Collections.reverse(result);

            return result;
        }

        private void dfs(
                List<List<Integer>> adj,
                boolean[] visited,
                List<Integer> result,
                int node) {

            visited[node] = true;

            // First, process all unvisited outgoing neighbors.
            for (int neighbor : adj.get(node)) {

                if (!visited[neighbor]) {
                    dfs(adj, visited, result, neighbor);
                }
            }

            /*
             * Add the current vertex after all its neighbors
             * have completed their DFS processing.
             *
             * This produces DFS finishing order.
             * We reverse the entire list after completing DFS.
             */
            result.add(node);
        }
    }


    /*
     * ================================================================
     * APPROACH 3: DFS + LINKEDLIST + addFirst()
     * ================================================================
     *
     * Strategy:
     *
     * This approach eliminates the need for an explicit stack
     * and also eliminates the need for Collections.reverse().
     *
     * Instead of appending each vertex at the end:
     *
     *     result.add(node);
     *
     * We prepend it at the beginning:
     *
     *     result.addFirst(node);
     *
     * Why does this work?
     *
     * Remember that DFS completion order is already the reverse
     * of the required topological order.
     *
     * Instead of storing that order and reversing it later,
     * we insert every completed vertex at the beginning.
     *
     * Example:
     *
     *     Graph:
     *         0 ---> 1 ---> 2
     *
     *     DFS completion:
     *
     *         Node 2 completes:
     *             addFirst(2)
     *             Result = [2]
     *
     *         Node 1 completes:
     *             addFirst(1)
     *             Result = [1, 2]
     *
     *         Node 0 completes:
     *             addFirst(0)
     *             Result = [0, 1, 2]
     *
     *     Final result:
     *         [0, 1, 2]
     *
     *     The result is already in topological order.
     *
     * Why LinkedList?
     *
     *     LinkedList implements Deque.
     *
     *     addFirst() inserts an element at the beginning in O(1) time.
     *
     *     Doing this V times takes O(V) total time.
     *
     *     If we used ArrayList.add(0, node), each insertion could
     *     require shifting existing elements, making the total
     *     insertion cost O(V^2).
     *
     * Complexity:
     *
     * TIME COMPLEXITY:
     *
     *     1. Initializing visited[]:
     *            O(V)
     *
     *     2. DFS traversal:
     *            O(V + E)
     *
     *     3. LinkedList.addFirst(node):
     *            O(1) per insertion.
     *            Exactly V insertions.
     *            Total = O(V)
     *
     *     Overall:
     *            O(V + E)
     *
     * SPACE COMPLEXITY:
     *
     *     1. visited[]:
     *            O(V)
     *
     *     2. LinkedList result:
     *            O(V)
     *
     *     3. Recursive DFS call stack:
     *            O(V) worst case.
     *
     *     Overall auxiliary space:
     *            O(V)
     *
     * Note:
     *     LinkedList stores additional node objects and references
     *     internally, so its constant memory overhead per element
     *     is higher than an ArrayList.
     */
    static class LinkedListAndAddFirst {

        public List<Integer> topoSort(int V, List<List<Integer>> adj) {

            boolean[] visited = new boolean[V];

            // LinkedList supports efficient insertion at the beginning.
            LinkedList<Integer> result = new LinkedList<>();

            // Process every connected component of the graph.
            for (int node = 0; node < V; node++) {

                if (!visited[node]) {
                    dfs(adj, visited, result, node);
                }
            }

            /*
             * No explicit reverse is required.
             *
             * Every completed vertex was inserted at the beginning,
             * so the result is already in topological order.
             */
            return result;
        }

        private void dfs(
                List<List<Integer>> adj,
                boolean[] visited,
                LinkedList<Integer> result,
                int node) {

            visited[node] = true;

            // Visit all unvisited outgoing neighbors first.
            for (int neighbor : adj.get(node)) {

                if (!visited[neighbor]) {
                    dfs(adj, visited, result, neighbor);
                }
            }

            /*
             * Prepend the current vertex instead of appending it.
             *
             * This automatically reverses DFS finishing order
             * as vertices are completed.
             */
            result.addFirst(node);
        }
    }


    /*
     * ================================================================
     * COMPARISON OF ALL THREE APPROACHES
     * ================================================================
     *
     *                         APPROACH 1       APPROACH 2       APPROACH 3
     *
     * Data structure          Stack            ArrayList        LinkedList
     *
     * Insert operation        push()           add()            addFirst()
     *
     * Final ordering          pop()             reverse()        Already correct
     *
     * Explicit reverse?       No               Yes              No
     *
     * DFS traversal           O(V + E)          O(V + E)         O(V + E)
     *
     * Overall time            O(V + E)          O(V + E)         O(V + E)
     *
     * Auxiliary space         O(V)              O(V)             O(V)
     *
     *
     * INTERVIEW TAKEAWAY:
     *
     * The fundamental algorithm is identical in all three approaches.
     *
     * The only difference is how we handle DFS finishing order:
     *
     *     1. Stack:
     *            Let LIFO reverse the finishing order.
     *
     *     2. ArrayList:
     *            Append the finishing order and reverse it afterward.
     *
     *     3. LinkedList:
     *            Prepend each completed vertex to build the
     *            topological order directly.
     *
     * All three approaches have O(V + E) time complexity
     * and O(V) auxiliary space complexity.
     *
     *
     * IMPORTANT INTERVIEW NOTES:
     *
     * 1. Why do we iterate from 0 to V - 1?
     *
     *    The graph can have disconnected components.
     *    Starting DFS from just one vertex might not visit every node.
     *    The outer loop guarantees that all vertices are processed.
     *
     * 2. Why do we add a node after visiting its neighbors?
     *
     *    A node must be completed after all the nodes reachable through
     *    its outgoing edges have been explored.
     *    This is the key property used by DFS topological sorting.
     *
     * 3. Does visited[] detect cycles?
     *
     *    No. A visited[] array only tells us whether a node was visited.
     *    It cannot distinguish between:
     *        - A node currently being explored.
     *        - A node whose DFS has already completed.
     *
     *    To detect cycles, use a three-state DFS approach:
     *        0 = Not visited
     *        1 = Currently visiting (on the recursion path)
     *        2 = Completely processed
     *
     *    An edge to a state-1 vertex indicates a cycle.
     *
     * 4. Can multiple valid topological orderings exist?
     *
     *    Yes. The result can depend on the order in which vertices
     *    and adjacency-list neighbors are processed.
     *    Different valid results are possible for the same DAG.
     *
     * 5. What is the worst-case recursion depth?
     *
     *    O(V), particularly when the graph forms a long chain.
     *    For very large graphs, recursive DFS can cause StackOverflowError.
     *    An iterative DFS implementation can avoid JVM recursion limits.
     */
}

