import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

class TopologicalSortBFSKhans {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {
        int[] indegree = new int[V];

        for (int node = 0; node < V; node++) {
            for (int neighbor : adj.get(node)) {
                indegree[neighbor]++;
            }
        }

        Queue<Integer> queue = new LinkedList<>();
        for (int node = 0; node < V; node++) {
            if (indegree[node] == 0) {
                queue.offer(node);
            }
        }

        List<Integer> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            int current = queue.poll();
            result.add(current);

            for (int neighbor : adj.get(current)) {
                indegree[neighbor]--;
                if (indegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        if (result.size() != V) {
            throw new IllegalStateException(
                    "Cycle detected! Topological sort not possible for graph with " + V + " vertices.");
        }

        return result;
    }

}













































import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * TOPOLOGICAL SORT USING BFS (KAHN'S ALGORITHM)
 *
 * A topological ordering of a Directed Acyclic Graph (DAG) is a linear
 * ordering of its vertices such that for every directed edge u -> v,
 * vertex u appears before vertex v.
 *
 * Kahn's Algorithm uses BFS and the concept of INDEGREE.
 *
 * INDEGREE:
 *
 *     Indegree of a vertex = Number of incoming edges to that vertex.
 *
 *     Example:
 *
 *           0 -----> 2
 *           |
 *           |
 *           v
 *           1 -----> 3
 *
 *     Indegree:
 *
 *           Node 0 = 0
 *           Node 1 = 1
 *           Node 2 = 1
 *           Node 3 = 2
 *
 *
 * CORE INTUITION:
 *
 *     A vertex with indegree 0 has no incoming dependencies.
 *
 *     Therefore, it can be safely added to the topological ordering.
 *
 *     Once we process a vertex:
 *
 *         1. Add it to the result.
 *         2. Visit all its outgoing neighbors.
 *         3. Decrease the indegree of each neighbor by 1.
 *         4. If a neighbor's indegree becomes 0, add it to the queue.
 *
 *     We repeat this process until the queue becomes empty.
 *
 *
 * ALGORITHM:
 *
 *     STEP 1: Calculate indegree for every vertex.
 *
 *         For every directed edge u -> v:
 *
 *             indegree[v]++;
 *
 *
 *     STEP 2: Add all vertices with indegree 0 to the queue.
 *
 *         These vertices have no incoming dependencies.
 *
 *
 *     STEP 3: Process vertices using BFS.
 *
 *         While the queue is not empty:
 *
 *             a. Remove a vertex from the queue.
 *
 *             b. Add it to the topological ordering.
 *
 *             c. Traverse all its outgoing neighbors.
 *
 *             d. Decrease the indegree of every neighbor.
 *
 *             e. If any neighbor's indegree becomes 0,
 *                add it to the queue.
 *
 *
 *     STEP 4: Detect cycles.
 *
 *         If the number of processed vertices is not equal to V,
 *         the graph contains a directed cycle.
 *
 *         Why?
 *
 *         Because vertices inside a cycle cannot become indegree 0
 *         through this process.
 *
 *         Therefore, they will never be processed.
 *
 *
 * EXAMPLE:
 *
 *     Graph:
 *
 *             0 -----> 2 -----> 3
 *             |
 *             |
 *             v
 *             1 -----> 3
 *
 *     Initial indegree:
 *
 *             Node 0 = 0
 *             Node 1 = 1
 *             Node 2 = 1
 *             Node 3 = 2
 *
 *
 *     Initially:
 *
 *             Queue  = [0]
 *             Result = []
 *
 *
 *     ITERATION 1:
 *
 *             Remove 0 from queue.
 *
 *             Result = [0]
 *
 *             Process outgoing edges:
 *
 *                 0 -> 1
 *                 0 -> 2
 *
 *             Decrease indegree:
 *
 *                 indegree[1] = 0
 *                 indegree[2] = 0
 *
 *             Both become eligible for processing.
 *
 *             Queue  = [1, 2]
 *             Result = [0]
 *
 *
 *     ITERATION 2:
 *
 *             Remove 1 from queue.
 *
 *             Result = [0, 1]
 *
 *             Process outgoing edge:
 *
 *                 1 -> 3
 *
 *             Decrease:
 *
 *                 indegree[3] = 1
 *
 *             Node 3 is not yet eligible.
 *
 *             Queue  = [2]
 *             Result = [0, 1]
 *
 *
 *     ITERATION 3:
 *
 *             Remove 2 from queue.
 *
 *             Result = [0, 1, 2]
 *
 *             Process outgoing edge:
 *
 *                 2 -> 3
 *
 *             Decrease:
 *
 *                 indegree[3] = 0
 *
 *             Node 3 becomes eligible.
 *
 *             Queue  = [3]
 *             Result = [0, 1, 2]
 *
 *
 *     ITERATION 4:
 *
 *             Remove 3 from queue.
 *
 *             Result = [0, 1, 2, 3]
 *
 *             Node 3 has no outgoing edges.
 *
 *             Queue  = []
 *
 *
 *     FINAL RESULT:
 *
 *             [0, 1, 2, 3]
 *
 *     Notice that another valid ordering is possible:
 *
 *             [0, 2, 1, 3]
 *
 *     The ordering depends on the order in which vertices enter
 *     and leave the queue.
 *
 *
 * TIME COMPLEXITY:
 *
 *     Let:
 *         V = Number of vertices.
 *         E = Number of directed edges.
 *
 *     STEP 1: Calculate indegree.
 *
 *         We iterate over every vertex and its adjacency list.
 *
 *         Every vertex is accessed once.
 *         Every directed edge is examined exactly once.
 *
 *         Time = O(V + E)
 *
 *
 *     STEP 2: Initialize queue.
 *
 *         We iterate through all V vertices.
 *
 *         Each vertex with indegree 0 is inserted into the queue
 *         at most once.
 *
 *         Time = O(V)
 *
 *
 *     STEP 3: BFS processing.
 *
 *         Every vertex is removed from the queue exactly once.
 *
 *         Every outgoing edge is examined exactly once when
 *         its source vertex is processed.
 *
 *         Queue operations (offer and poll) take O(1) amortized time.
 *
 *         Processing vertices = O(V)
 *         Processing edges   = O(E)
 *
 *         Total = O(V + E)
 *
 *
 *     STEP 4: Cycle detection.
 *
 *         Checking result.size() != V takes O(1).
 *
 *
 *     OVERALL TIME COMPLEXITY:
 *
 *         O(V + E) + O(V) + O(V + E) + O(1)
 *
 *         = O(V + E)
 *
 *
 * SPACE COMPLEXITY:
 *
 *     1. Indegree array:
 *
 *            int[V]
 *
 *            O(V)
 *
 *     2. Queue:
 *
 *            In the worst case, all V vertices can have indegree 0.
 *
 *            O(V)
 *
 *     3. Result:
 *
 *            Stores all V vertices.
 *
 *            O(V)
 *
 *     TOTAL AUXILIARY SPACE:
 *
 *         O(V)
 *
 *     The input adjacency list is not included.
 *
 *
 * IMPORTANT:
 *
 *     Kahn's Algorithm does not require recursion.
 *
 *     Therefore, unlike recursive DFS-based topological sorting,
 *     it does not have a risk of JVM StackOverflowError due to
 *     deep recursive calls.
 */
class TopologicalSortBFSKhans {

    public List<Integer> topoSort(int V, List<List<Integer>> adj) {

        /*
         * STEP 1: CALCULATE INDEGREE
         *
         * indegree[i] represents the number of incoming edges
         * to vertex i.
         *
         * Initially, every vertex has indegree 0 because Java
         * initializes integer array elements to 0.
         */
        int[] indegree = new int[V];

        /*
         * Traverse the entire adjacency list.
         *
         * For every edge:
         *
         *     node -> neighbor
         *
         * Increment the indegree of neighbor because it has
         * one incoming edge from node.
         */
        for (int node = 0; node < V; node++) {

            for (int neighbor : adj.get(node)) {

                indegree[neighbor]++;
            }
        }

        /*
         * STEP 2: INITIALIZE QUEUE
         *
         * Add all vertices with indegree 0.
         *
         * These vertices have no incoming dependencies.
         * Therefore, they can be processed immediately.
         *
         * ArrayDeque is used instead of LinkedList because it
         * provides efficient queue operations with less overhead.
         */
        Queue<Integer> queue = new ArrayDeque<>();

        for (int node = 0; node < V; node++) {

            if (indegree[node] == 0) {

                queue.offer(node);
            }
        }

        /*
         * Stores the final topological ordering.
         *
         * A vertex is added here when it is removed from the queue.
         */
        List<Integer> result = new ArrayList<>();

        /*
         * STEP 3: BFS PROCESSING
         *
         * Continue processing vertices until the queue becomes empty.
         */
        while (!queue.isEmpty()) {

            /*
             * Remove a vertex whose indegree is currently 0.
             *
             * Since it has no remaining incoming dependencies,
             * we can safely place it in the topological ordering.
             */
            int current = queue.poll();

            // Add the processed vertex to the final ordering.
            result.add(current);

            /*
             * Process every outgoing neighbor of the current vertex.
             *
             * Since current is now processed, we can effectively
             * remove all outgoing edges from current.
             *
             * Removing current -> neighbor reduces neighbor's indegree
             * by 1.
             */
            for (int neighbor : adj.get(current)) {

                /*
                 * One incoming edge of neighbor has effectively
                 * been removed.
                 */
                indegree[neighbor]--;

                /*
                 * If indegree becomes 0:
                 *
                 *     All incoming dependencies of this neighbor
                 *     have been processed.
                 *
                 *     Therefore, it is now eligible for processing.
                 *
                 *     Add it to the queue.
                 */
                if (indegree[neighbor] == 0) {

                    queue.offer(neighbor);
                }
            }
        }

        /*
         * STEP 4: CYCLE DETECTION
         *
         * In a DAG:
         *
         *     Every vertex will eventually have indegree 0 and
         *     will be processed.
         *
         *     Therefore:
         *
         *         result.size() == V
         *
         *
         * In a graph containing a directed cycle:
         *
         *     Vertices participating in the cycle will retain
         *     positive indegree because none of the cycle's
         *     incoming dependencies can be removed first.
         *
         *     Consequently, those vertices will never enter
         *     the queue.
         *
         *     Therefore:
         *
         *         result.size() < V
         *
         *
         * If not all vertices were processed, topological sorting
         * is impossible.
         */
        if (result.size() != V) {

            throw new IllegalStateException(
                    "Cycle detected! Topological sort not possible "
                    + "for graph with " + V + " vertices."
            );
        }

        return result;
    }
}


/*
 * ================================================================
 * IMPORTANT INTERVIEW TAKEAWAYS
 * ================================================================
 *
 * 1. WHY DO WE USE INDEGREE?
 *
 *    Indegree tells us how many incoming dependencies a vertex has.
 *
 *    A vertex with indegree 0 can be safely processed because
 *    no unprocessed vertex has an incoming dependency pointing to it.
 *
 *
 * 2. WHY DO WE DECREMENT INDEGREE?
 *
 *    Once we process a vertex, its outgoing edges are effectively
 *    removed from the remaining graph.
 *
 *    Every outgoing edge contributes one incoming dependency
 *    to its destination.
 *
 *    Therefore, we decrement the destination's indegree.
 *
 *
 * 3. WHY DO WE ADD A NEIGHBOR ONLY WHEN INDEGREE BECOMES 0?
 *
 *    Because all incoming dependencies of that neighbor have now
 *    been processed.
 *
 *    It is now safe to add it to the topological ordering.
 *
 *
 * 4. HOW DOES KAHN'S ALGORITHM DETECT CYCLES?
 *
 *    By comparing the number of processed vertices with V.
 *
 *        result.size() != V
 *
 *    This means some vertices could not be processed.
 *
 *    Therefore, the graph contains a directed cycle.
 *
 *
 * 5. DO WE NEED visited[] OR inPath[]?
 *
 *    NO.
 *
 *    Kahn's algorithm uses indegree to determine which vertices
 *    can be processed.
 *
 *    It does not require DFS-style visited[] or inPath[] arrays.
 *
 *
 * 6. CAN MULTIPLE TOPOLOGICAL ORDERS EXIST?
 *
 *    YES.
 *
 *    Consider:
 *
 *         0       1
 *          \     /
 *           \   /
 *             2
 *
 *    Both 0 and 1 initially have indegree 0.
 *
 *    Depending on queue ordering, valid results include:
 *
 *         [0, 1, 2]
 *         [1, 0, 2]
 *
 *
 * 7. HOW CAN WE IDENTIFY WHETHER A DAG HAS A UNIQUE TOPOLOGICAL ORDER?
 *
 *    During Kahn's algorithm, check the queue size before removing
 *    a vertex.
 *
 *    If the queue contains more than one vertex at any point,
 *    there are multiple choices for the next vertex.
 *
 *    This means the topological ordering is not unique.
 *
 *    If the queue contains exactly one vertex at every processing
 *    step, the topological ordering is unique.
 *
 *
 * 8. WHAT IF ALL VERTICES HAVE INDEGREE 0?
 *
 *    Every vertex is initially added to the queue.
 *
 *    This is valid for a graph containing V isolated vertices.
 *
 *    The resulting topological ordering can be any permutation
 *    of those vertices.
 *
 *
 * 9. WHAT IS THE WORST-CASE SPACE COMPLEXITY?
 *
 *    O(V).
 *
 *    Unlike recursive DFS, Kahn's Algorithm does not consume
 *    recursive call-stack space.
 */
