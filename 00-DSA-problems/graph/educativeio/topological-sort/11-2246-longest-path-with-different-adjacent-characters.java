import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * SORT ITEMS BY GROUPS RESPECTING DEPENDENCIES (LeetCode 1203)
 * ============================================================================
 * 
 * STATEMENT:
 * You have 'n' items (0 to n-1) and 'm' groups. The array 'group' specifies 
 * which group an item belongs to. If group[i] == -1, the item belongs to no 
 * existing group and should form its own unique group.
 * You are also given 'beforeItems' where beforeItems[i] lists all items that 
 * MUST come before item 'i'.
 * Return an ordering of items such that:
 * 1. All dependencies are respected (item A comes before item B if required).
 * 2. Group continuity is maintained (all items in the same group appear consecutively).
 * If impossible, return an empty array.
 * 
 * ----------------------------------------------------------------------------
 * RESTATING THE PROBLEM:
 * Imagine you are scheduling tasks for different projects (groups). 
 * Tasks belonging to the same project must be executed back-to-back (no interleaving 
 * projects). On top of that, some tasks depend on the completion of other tasks, 
 * which might be in the same project or a completely different one.
 * To solve this, we need to sort the projects (groups) themselves into a valid 
 * sequence, and independently sort the tasks (items) within each project.
 * This translates directly to solving TWO Topological Sorts simultaneously:
 * one for the groups, and one for the items.
 * 
 * ----------------------------------------------------------------------------
 * CLARIFYING QUESTIONS FOR THE INTERVIEWER (4-10):
 * 1. Q: How should we treat items with group[i] == -1?
 *    A: They behave entirely as their own isolated group of size 1.
 * 2. Q: Can there be duplicate dependencies in beforeItems?
 *    A: The problem constraints state beforeItems[i] contains no duplicates.
 * 3. Q: Is it possible for a group to be split into two chunks?
 *    A: No, that violates the group continuity rule. If dependencies force a split, 
 *       we must return an empty array.
 * 4. Q: What if a circular dependency exists between items?
 *    A: Return an empty array.
 * 5. Q: What if a circular dependency exists between groups?
 *    A: Return an empty array.
 * 6. Q: Can there be multiple valid arrangements?
 *    A: Yes, any valid sorting that respects all constraints is acceptable.
 * 
 * ----------------------------------------------------------------------------
 * HOW TO APPROACH THIS PROBLEM IN INTERVIEWS:
 * 1. Acknowledge the Complexity: State clearly that the continuity constraint 
 *    means we cannot just perform a single topological sort on the items. 
 * 2. State the Strategy: "We will perform a Two-Level Topological Sort. First, 
 *    we isolate the '-1' groups by assigning them unique group IDs. Then, we 
 *    build two directed graphs: an Item Graph and a Group Graph."
 * 3. Detail the graphs:
 *    - Item Graph: Tracks standard item-to-item dependencies.
 *    - Group Graph: If Item A (Group 1) must precede Item B (Group 2), then 
 *      Group 1 must precede Group 2.
 * 4. Cycle Detection: Use Kahn's algorithm (BFS) for both. If either sort fails 
 *    to process all nodes, a cycle exists -> return empty.
 * 5. Assembly: Group the topologically sorted items by their group ID. Then, 
 *    iterate through the topologically sorted groups, appending their items to 
 *    the final result array.
 * 
 * ----------------------------------------------------------------------------
 * TIME & SPACE COMPLEXITY ANALYSIS:
 * - Time: O(V + E) where V is the number of items and E is the total number of 
 *   dependencies. We traverse items and edges a constant number of times.
 * - Space: O(V + E) to store the Item Graph, Group Graph, and in-degree arrays.
 * 
 * ============================================================================
 */
public class SortItemsByGroups {

    /**
     * ========================================================================
     * SOLUTION: DOUBLE TOPOLOGICAL SORT (KAHN'S ALGORITHM)
     * ========================================================================
     * 
     * VISUAL TRACING & BREAKDOWN:
     * n = 5, m = 2
     * group = [0, -1, 1, 0, 1]
     * beforeItems = [[], [0], [], [1], [2]]
     * 
     * Step 1: Assign unique groups to '-1'.
     * New groups start at m (which is 2).
     * Item 1 gets group 2.
     * New group array: [0, 2, 1, 0, 1]. Total groups = 3.
     * 
     * Step 2: Build Graphs
     * Dependencies:
     * Item 0 -> Item 1  | Group 0 -> Group 2
     * Item 1 -> Item 3  | Group 2 -> Group 0
     * Item 2 -> Item 4  | Group 1 -> Group 1 (Intra-group, ignore for Group Graph)
     * 
     * Look closely at the Group Graph: 
     * Group 0 -> Group 2 AND Group 2 -> Group 0.
     * THIS IS A CYCLE! Group 0 must finish before Group 2, but Group 2 must 
     * finish before Group 0. 
     * 
     * Because of this cycle, our Group Topo-Sort will fail, correctly causing us 
     * to return an empty array.
     */
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // Step 1: Re-assign all items with group == -1 to unique group IDs
        int groupId = m;
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = groupId++;
            }
        }
        int numGroups = groupId;

        // Step 2: Initialize Graphs and In-Degree arrays
        // Item Graph uses standard lists.
        List<List<Integer>> itemGraph = new ArrayList<>();
        for (int i = 0; i < n; i++) itemGraph.add(new ArrayList<>());
        int[] itemInDegree = new int[n];

        // Group Graph uses Sets to prevent duplicate edges inflating in-degrees.
        List<Set<Integer>> groupGraph = new ArrayList<>();
        for (int i = 0; i < numGroups; i++) groupGraph.add(new HashSet<>());
        int[] groupInDegree = new int[numGroups];

        // Step 3: Populate Graphs
        for (int currItem = 0; currItem < n; currItem++) {
            for (int prevItem : beforeItems.get(currItem)) {
                // Item Dependency
                itemGraph.get(prevItem).add(currItem);
                itemInDegree[currItem]++;

                // Group Dependency (only if they belong to different groups)
                int prevGroup = group[prevItem];
                int currGroup = group[currItem];
                
                if (prevGroup != currGroup) {
                    // Only increment in-degree if this is a newly discovered relationship
                    if (groupGraph.get(prevGroup).add(currGroup)) {
                        groupInDegree[currGroup]++;
                    }
                }
            }
        }

        // Step 4: Perform Topological Sort on both Items and Groups
        List<Integer> itemOrder = topologicalSort(itemGraph, itemInDegree, n);
        List<Integer> groupOrder = topologicalSort(groupGraph, groupInDegree, numGroups);

        // If either topological sort fails (returns a list smaller than total nodes), 
        // a cycle exists. It is impossible to schedule.
        if (itemOrder.size() < n || groupOrder.size() < numGroups) {
            return new int[0];
        }

        // Step 5: Map Topologically Sorted Items to their respective Groups
        // Using a Map where the value is a List maintains the topological insertion order!
        Map<Integer, List<Integer>> groupedItems = new HashMap<>();
        for (int item : itemOrder) {
            int gId = group[item];
            groupedItems.putIfAbsent(gId, new ArrayList<>());
            groupedItems.get(gId).add(item);
        }

        // Step 6: Assemble final result based on the Group Topological Order
        int[] result = new int[n];
        int index = 0;
        
        for (int gId : groupOrder) {
            // Not every group might have items if it was just an empty placeholder
            if (groupedItems.containsKey(gId)) {
                for (int item : groupedItems.get(gId)) {
                    result[index++] = item;
                }
            }
        }

        return result;
    }

    /**
     * Helper method to perform Kahn's Algorithm for Topological Sorting.
     * Works with both List<List<Integer>> and List<Set<Integer>> due to wildcard bounds.
     * 
     * @param graph The adjacency list representation of the directed graph.
     * @param inDegree The array tracking the number of prerequisites for each node.
     * @param numNodes The total number of nodes in the graph.
     * @return A List containing the topological order. If a cycle exists, the list size will be < numNodes.
     */
    private List<Integer> topologicalSort(List<? extends Collection<Integer>> graph, int[] inDegree, int numNodes) {
        Queue<Integer> queue = new LinkedList<>();
        
        // Add all nodes with 0 in-degree (no prerequisites) to queue
        for (int i = 0; i < numNodes; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
            }
        }
        
        List<Integer> sortedOrder = new ArrayList<>();
        
        while (!queue.isEmpty()) {
            int current = queue.poll();
            sortedOrder.add(current);
            
            // Resolve dependencies for neighbors
            for (int neighbor : graph.get(current)) {
                inDegree[neighbor]--;
                if (inDegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }
        
        return sortedOrder;
    }

    /**
     * ========================================================================
     * MAIN METHOD & TESTING (Using modern Java Records & Streams)
     * ========================================================================
     */
    
    // Record to hold structured test case data
    record TestCase(int n, int m, int[] group, List<List<Integer>> beforeItems, boolean expectValid, String description) {}

    public static void main(String[] args) {
        SortItemsByGroups solver = new SortItemsByGroups();

        var testCases = List.of(
            new TestCase(
                8, 
                2, 
                new int[]{-1, -1, 1, 0, 0, 1, 0, -1}, 
                List.of(
                    List.of(),       // 0
                    List.of(6),      // 1
                    List.of(5),      // 2
                    List.of(6),      // 3
                    List.of(3, 6),   // 4
                    List.of(),       // 5
                    List.of(),       // 6
                    List.of()        // 7
                ),
                true, 
                "Standard Valid Group Sorting"
            ),
            new TestCase(
                8, 
                2, 
                new int[]{-1, -1, 1, 0, 0, 1, 0, -1}, 
                List.of(
                    List.of(),       // 0
                    List.of(6),      // 1
                    List.of(5),      // 2
                    List.of(6),      // 3
                    List.of(3, 6),   // 4
                    List.of(),       // 5
                    List.of(4),      // 6 (Cycle introduced here: 4 depends on 6, 6 depends on 4)
                    List.of()        // 7
                ),
                false, 
                "Cyclic Dependency within Items"
            ),
            new TestCase(
                5, 
                2, 
                new int[]{0, -1, 1, 0, 1}, 
                List.of(
                    List.of(),       // 0
                    List.of(0),      // 1
                    List.of(),       // 2
                    List.of(1),      // 3
                    List.of(2)       // 4
                ),
                false, 
                "Cyclic Dependency between Groups (0 -> -1 -> 0)"
            )
        );

        System.out.println("Running test cases for Sort Items by Groups Respecting Dependencies...");
        System.out.println("-".repeat(90));

        IntStream.range(0, testCases.size()).forEach(i -> {
            var tc = testCases.get(i);
            
            int[] result = solver.sortItems(tc.n(), tc.m(), tc.group(), tc.beforeItems());
            
            boolean isValid = result.length > 0;
            boolean passed = isValid == tc.expectValid();
            
            System.out.printf("Test Case %d: %s\n", i + 1, tc.description());
            System.out.printf("Expected Valid? %b | Got Valid? %b\n", tc.expectValid(), isValid);
            System.out.printf("Status: %s\n", passed ? "✅ PASSED" : "❌ FAILED");
            
            if (isValid) {
                System.out.println("Result Order: " + Arrays.toString(result));
            } else {
                System.out.println("Result Order: [] (Empty, due to cycle or impossibility)");
            }
            System.out.println("-".repeat(90));
        });
    }
}


























































/*
 * LeetCode 2246 - Longest Path With Different Adjacent Characters
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given a rooted tree containing n nodes numbered from 0 to n - 1.
 *
 * The tree is represented by:
 *
 *     parent[i]
 *
 * where parent[i] is the parent of node i.
 *
 * The root is node 0:
 *
 *     parent[0] = -1
 *
 * We are also given a string s:
 *
 *     s[i] = Character assigned to node i.
 *
 * We need to find the length of the LONGEST PATH in the tree such that
 * every pair of adjacent nodes on the path has different characters.
 *
 * Important:
 *
 *     1. The path can start and end at ANY nodes.
 *
 *     2. The path does not necessarily have to pass through the root.
 *
 *     3. A path can move upward and downward in the rooted tree.
 *
 *     4. The path must satisfy:
 *
 *            s[u] != s[v]
 *
 *        for every pair of adjacent nodes u and v on the path.
 *
 *     5. Return the number of NODES in the path, not the number of edges.
 *
 *
 * CONSTRAINTS:
 *
 *     1 <= n <= 100,000
 *
 *     parent[0] = -1
 *
 *     parent represents a valid tree.
 *
 *     s.length() == n
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * Consider Example 1:
 *
 *     parent = [-1, 0, 0, 1, 1, 2]
 *
 *     s = "abacbe"
 *
 * Tree:
 *
 *                 0(a)
 *                /    \
 *             1(b)    2(a)
 *             / \       \
 *          3(c) 4(b)    5(e)
 *
 *
 * We need the longest path where adjacent nodes have different characters.
 *
 * Consider:
 *
 *     0 -> 1 -> 3
 *
 * Characters:
 *
 *     a -> b -> c
 *
 * Every adjacent pair has different characters.
 *
 * Path length = 3 nodes.
 *
 * Another path:
 *
 *     3 -> 1 -> 4
 *
 * Characters:
 *
 *     c -> b -> b
 *
 * This is invalid because nodes 1 and 4 have the same character.
 *
 * Another path:
 *
 *     3 -> 1 -> 0 -> 2 -> 5
 *
 * Characters:
 *
 *     c -> b -> a -> a -> e
 *
 * This is invalid because nodes 0 and 2 both have character 'a'.
 *
 * Therefore:
 *
 *     Answer = 3.
 *
 *
 * ========================================================================
 * 2. THE MOST IMPORTANT OBSERVATION
 * ========================================================================
 *
 * This is a TREE problem.
 *
 * In a tree, there is exactly ONE simple path between any two nodes.
 *
 * We need the longest path satisfying the adjacent-character condition.
 *
 * The path can:
 *
 *     - Start inside one subtree.
 *     - Move upward toward a common ancestor.
 *     - Move downward into another subtree.
 *
 * Therefore, we cannot simply calculate the longest path starting
 * from the root.
 *
 * The optimal path might be entirely inside a subtree or pass through
 * some internal node.
 *
 *
 * EXAMPLE:
 *
 *                 0(a)
 *                /    \
 *             1(b)    2(c)
 *             / \      / \
 *          3(c) 4(d) 5(a) 6(e)
 *
 * One valid path:
 *
 *     3 -> 1 -> 0 -> 2 -> 6
 *
 * Characters:
 *
 *     c -> b -> a -> c -> e
 *
 * Length = 5.
 *
 * Notice:
 *
 *     This path starts in the left subtree.
 *
 *     It passes through the root.
 *
 *     It continues into the right subtree.
 *
 * The root is effectively the turning point of the path.
 *
 *
 * ========================================================================
 * 3. CORE DP OBSERVATION - THE TWO LONGEST CHILD PATHS
 * ========================================================================
 *
 * Consider any node u.
 *
 * We want to calculate the longest valid path that:
 *
 *     1. Starts at node u.
 *
 *     2. Goes DOWNWARD through its descendants.
 *
 *     3. Satisfies the different-adjacent-character condition.
 *
 * Define:
 *
 *     longestDownward[u]
 *
 * Meaning:
 *
 *     Length of the longest valid downward path that starts at u
 *     and continues into at most one of its child subtrees.
 *
 * This path includes node u itself.
 *
 *
 * EXAMPLE:
 *
 *                 0(a)
 *                /    \
 *             1(b)    2(c)
 *             / \      / \
 *          3(c) 4(d) 5(a) 6(e)
 *
 * For node 1:
 *
 *     Node 1 has character b.
 *
 *     Child 3 has character c.
 *
 *     Child 4 has character d.
 *
 * Both children have characters different from node 1.
 *
 * Downward paths:
 *
 *     1 -> 3
 *         Length = 2
 *
 *     1 -> 4
 *         Length = 2
 *
 * Therefore:
 *
 *     longestDownward[1] = 2
 *
 *
 * FOR A NODE, WHY DO WE NEED TWO LONGEST CHILD PATHS?
 *
 * Because the longest overall path passing through a node can use:
 *
 *     - One child subtree on one side.
 *     - Another child subtree on the other side.
 *
 * A simple path can enter the node from one direction and leave
 * through at most one other direction.
 *
 * In a rooted tree, if the path turns at node u, it can use at most
 * TWO child subtrees of u.
 *
 * Therefore, for each node we need:
 *
 *     longestChildPath1
 *
 *         Longest valid downward path from a child.
 *
 *     longestChildPath2
 *
 *         Second-longest valid downward path from another child.
 *
 *
 * EXAMPLE:
 *
 *                 u(a)
 *              /    |    \
 *             /     |     \
 *          child1 child2 child3
 *
 * Suppose the valid downward path lengths are:
 *
 *     child1 = 5
 *     child2 = 3
 *     child3 = 2
 *
 * The two largest values are:
 *
 *     longestChildPath1 = 5
 *     longestChildPath2 = 3
 *
 * A path passing through u can combine them:
 *
 *     5 + 1 + 3 = 9
 *
 * Why +1?
 *
 * Because we must include node u itself.
 *
 *
 * ========================================================================
 * 4. THE CHARACTER CONDITION
 * ========================================================================
 *
 * Not every child can contribute to the path.
 *
 * Suppose:
 *
 *     u has character 'a'.
 *
 *     child has character 'a'.
 *
 * We cannot connect u and child because adjacent characters are equal.
 *
 * Therefore, a child contributes only when:
 *
 *     s[u] != s[child]
 *
 *
 * IMPORTANT:
 *
 * If a child has the same character as its parent:
 *
 *     We cannot use that child to extend the path through the parent.
 *
 * BUT:
 *
 *     The child's subtree may still contain a valid path.
 *
 * We must still process that child's subtree independently.
 *
 * Example:
 *
 *                 0(a)
 *                /
 *              1(a)
 *             /   \
 *           2(b)  3(c)
 *
 * The edge:
 *
 *     0(a) -> 1(a)
 *
 * cannot be used.
 *
 * But this path inside the subtree is valid:
 *
 *     2(b) -> 1(a) -> 3(c)
 *
 * Length = 3.
 *
 * Therefore:
 *
 *     We always calculate the answer for every node.
 *
 *     We only exclude an invalid child connection when calculating
 *     its parent's downward paths.
 *
 *
 * ========================================================================
 * 5. DP RECURRENCE
 * ========================================================================
 *
 * For every node u, maintain:
 *
 *     best1 = Longest valid downward path among its children.
 *
 *     best2 = Second-longest valid downward path among its children.
 *
 * Only consider child v when:
 *
 *     s[u] != s[v]
 *
 *
 * RECURRENCE 1: LONGEST DOWNWARD PATH
 *
 *     longestDownward[u] = 1 + best1
 *
 * Why +1?
 *
 * Because the path includes node u itself.
 *
 * If no valid child exists:
 *
 *     best1 = 0
 *
 *     longestDownward[u] = 1
 *
 *
 * RECURRENCE 2: LONGEST PATH PASSING THROUGH u
 *
 *     pathThroughU = best1 + 1 + best2
 *
 * Why?
 *
 *     best1:
 *
 *         Longest path extending into one child subtree.
 *
 *     1:
 *
 *         Current node u.
 *
 *     best2:
 *
 *         Second-longest path extending into another child subtree.
 *
 *
 * RECURRENCE 3: GLOBAL ANSWER
 *
 *     answer = max(answer, pathThroughU)
 *
 * We calculate this for every node.
 *
 * The maximum is the longest valid path anywhere in the tree.
 *
 *
 * ========================================================================
 * 6. WHY DO WE NEED POSTORDER / BOTTOM-UP PROCESSING?
 * ========================================================================
 *
 * To calculate:
 *
 *     longestDownward[u]
 *
 * We need the downward paths of u's children.
 *
 * Therefore, children must be processed before their parent.
 *
 * This is POSTORDER traversal.
 *
 * Example:
 *
 *                 0
 *                / \
 *               1   2
 *              / \
 *             3   4
 *
 * Required processing order:
 *
 *     3, 4, 1, 2, 0
 *
 * Why?
 *
 * First calculate:
 *
 *     longestDownward[3]
 *     longestDownward[4]
 *
 * Then calculate:
 *
 *     longestDownward[1]
 *
 * Node 2 can be calculated independently.
 *
 * Finally calculate:
 *
 *     longestDownward[0]
 *
 * because the values for nodes 1 and 2 are already available.
 *
 *
 * ========================================================================
 * 7. APPROACH 1: ITERATIVE POSTORDER + TREE DP
 * ========================================================================
 *
 * THIS IS MY RECOMMENDED SOLUTION FOR JAVA.
 *
 * We could use recursive DFS to achieve postorder traversal.
 *
 * However:
 *
 *     n can be 100,000.
 *
 * A tree could be a straight chain:
 *
 *     0 -> 1 -> 2 -> 3 -> ... -> 99,999
 *
 * Recursive DFS could create 100,000 nested calls.
 *
 * Java may throw StackOverflowError.
 *
 * Therefore, we will generate a traversal order iteratively
 * and process it in reverse.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: BUILD CHILDREN ADJACENCY LIST
 * ------------------------------------------------------------------------
 *
 * The parent array tells us the parent of every node.
 *
 * Convert it into:
 *
 *     children[parent].add(node)
 *
 * Example:
 *
 *     parent = [-1, 0, 0, 1, 1, 2]
 *
 * Children:
 *
 *     children[0] = [1, 2]
 *
 *     children[1] = [3, 4]
 *
 *     children[2] = [5]
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: GENERATE A ROOT-FIRST TRAVERSAL ORDER
 * ------------------------------------------------------------------------
 *
 * Start from root 0.
 *
 * Use an iterative stack or queue.
 *
 * Example:
 *
 *                 0
 *                / \
 *               1   2
 *              / \
 *             3   4
 *
 * One possible traversal order:
 *
 *     [0, 2, 1, 4, 3]
 *
 * This is not necessarily preorder or postorder.
 *
 * We only need the property:
 *
 *     Every parent appears before its children.
 *
 * Since we are traversing from root toward descendants, this property
 * is naturally satisfied.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: PROCESS THE ORDER IN REVERSE
 * ------------------------------------------------------------------------
 *
 * Reverse:
 *
 *     [3, 4, 1, 2, 0]
 *
 * Now every child appears before its parent.
 *
 * This gives us the bottom-up processing order we need.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: CALCULATE THE TWO BEST CHILD PATHS
 * ------------------------------------------------------------------------
 *
 * For every node:
 *
 *     best1 = 0
 *     best2 = 0
 *
 * Iterate over its children.
 *
 * For every child:
 *
 *     If s[node] == s[child]:
 *
 *         Ignore this child for extending through node.
 *
 *     Otherwise:
 *
 *         candidate = longestDownward[child]
 *
 *         Update best1 and best2.
 *
 *
 * TOP TWO UPDATE:
 *
 *     if candidate > best1:
 *
 *         best2 = best1
 *
 *         best1 = candidate
 *
 *     else if candidate > best2:
 *
 *         best2 = candidate
 *
 *
 * After processing every child:
 *
 *     longestDownward[node] = 1 + best1
 *
 *     candidateAnswer = 1 + best1 + best2
 *
 *     answer = max(answer, candidateAnswer)
 *
 *
 * ========================================================================
 * 8. DRY RUN - EXAMPLE 1
 * ========================================================================
 *
 * Input:
 *
 *     parent = [-1, 0, 0, 1, 1, 2]
 *
 *     s = "abacbe"
 *
 *
 * TREE:
 *
 *                 0(a)
 *                /    \
 *             1(b)    2(a)
 *             / \       \
 *          3(c) 4(b)    5(e)
 *
 *
 * ROOT-FIRST ORDER:
 *
 *     [0, 2, 1, 5, 4, 3]
 *
 * REVERSE ORDER:
 *
 *     [3, 4, 5, 1, 2, 0]
 *
 *
 * PROCESS NODE 3:
 *
 *     Node 3 has no children.
 *
 *     best1 = 0
 *     best2 = 0
 *
 *     longestDownward[3] = 1
 *
 *     pathThrough3 = 1
 *
 *     answer = 1
 *
 *
 * PROCESS NODE 4:
 *
 *     Node 4 has no children.
 *
 *     longestDownward[4] = 1
 *
 *     pathThrough4 = 1
 *
 *     answer = 1
 *
 *
 * PROCESS NODE 5:
 *
 *     Node 5 has no children.
 *
 *     longestDownward[5] = 1
 *
 *     pathThrough5 = 1
 *
 *     answer = 1
 *
 *
 * PROCESS NODE 1:
 *
 *     s[1] = 'b'
 *
 *     Children:
 *
 *         Node 3 -> 'c'
 *         Node 4 -> 'b'
 *
 *     Check Node 3:
 *
 *         'b' != 'c'
 *
 *         Valid contribution.
 *
 *         candidate = longestDownward[3] = 1
 *
 *         best1 = 1
 *         best2 = 0
 *
 *     Check Node 4:
 *
 *         'b' == 'b'
 *
 *         Invalid connection.
 *
 *         Ignore it for node 1's downward path.
 *
 *     Therefore:
 *
 *         longestDownward[1] = 1 + 1 = 2
 *
 *     pathThrough1 = 1 + 1 + 0 = 2
 *
 *     answer = 2
 *
 *
 * PROCESS NODE 2:
 *
 *     s[2] = 'a'
 *
 *     Child:
 *
 *         Node 5 -> 'e'
 *
 *     'a' != 'e'
 *
 *     Valid contribution:
 *
 *         candidate = longestDownward[5] = 1
 *
 *     best1 = 1
 *     best2 = 0
 *
 *     longestDownward[2] = 2
 *
 *     pathThrough2 = 2
 *
 *     answer = 2
 *
 *
 * PROCESS NODE 0:
 *
 *     s[0] = 'a'
 *
 *     Children:
 *
 *         Node 1 -> 'b'
 *         Node 2 -> 'a'
 *
 *     Check Node 1:
 *
 *         'a' != 'b'
 *
 *         candidate = longestDownward[1] = 2
 *
 *         best1 = 2
 *         best2 = 0
 *
 *     Check Node 2:
 *
 *         'a' == 'a'
 *
 *         Invalid connection.
 *
 *         Ignore it.
 *
 *     Therefore:
 *
 *         longestDownward[0] = 1 + 2 = 3
 *
 *         pathThrough0 = 1 + 2 + 0 = 3
 *
 *         answer = 3
 *
 *
 * FINAL ANSWER:
 *
 *     3
 *
 *
 * ========================================================================
 * 9. DRY RUN - EXAMPLE 2
 * ========================================================================
 *
 * Input:
 *
 *     parent = [-1, 0, 0, 0]
 *
 *     s = "aabc"
 *
 * Tree:
 *
 *                0(a)
 *              /  |  \
 *             1(a) 2(b) 3(c)
 *
 *
 * Process leaves:
 *
 *     Node 1:
 *
 *         longestDownward[1] = 1
 *
 *     Node 2:
 *
 *         longestDownward[2] = 1
 *
 *     Node 3:
 *
 *         longestDownward[3] = 1
 *
 *
 * Process root 0:
 *
 *     Node 0 has character 'a'.
 *
 *     Child 1 has character 'a'.
 *
 *         Invalid connection.
 *
 *     Child 2 has character 'b'.
 *
 *         Valid.
 *
 *         candidate = 1
 *
 *     Child 3 has character 'c'.
 *
 *         Valid.
 *
 *         candidate = 1
 *
 *     Therefore:
 *
 *         best1 = 1
 *         best2 = 1
 *
 *     longestDownward[0] = 1 + 1 = 2
 *
 *     pathThrough0 = 1 + 1 + 1 = 3
 *
 * Answer = 3.
 *
 * One valid path:
 *
 *     2 -> 0 -> 3
 *
 * Characters:
 *
 *     b -> a -> c
 *
 *
 * ========================================================================
 * 10. WHY DO WE ONLY NEED THE TWO LONGEST CHILD PATHS?
 * ========================================================================
 *
 * Suppose a node has five children with valid downward path lengths:
 *
 *     8, 6, 4, 3, 2
 *
 * A simple path passing through the current node can use at most
 * two child branches.
 *
 * It cannot use three branches because that would require the path
 * to split at the current node.
 *
 * A path is not allowed to branch.
 *
 * Therefore, the best path through this node uses:
 *
 *     8 + 1 + 6 = 15
 *
 * The remaining values cannot improve the path through this node.
 *
 * However, those other child subtrees are independently processed,
 * so they may still contain a longer path entirely within themselves.
 *
 *
 * ========================================================================
 * 11. APPROACH 2: LEAF-TO-ROOT KAHN'S ALGORITHM
 * ========================================================================
 *
 * There is another elegant iterative solution.
 *
 * Instead of building a children adjacency list and generating
 * postorder traversal, we can process nodes from LEAVES toward ROOT.
 *
 * This resembles Kahn's topological sorting algorithm.
 *
 * It is especially useful because:
 *
 *     We do NOT need to build an adjacency list.
 *
 * We already know each node's parent from parent[].
 *
 *
 * CORE IDEA:
 *
 * Maintain:
 *
 *     childCount[node]
 *
 *         Number of direct children of this node.
 *
 * Initially, every leaf has:
 *
 *     childCount[node] = 0
 *
 * Leaves have no children, so we can calculate their downward DP
 * immediately.
 *
 * Once a child has been processed, it contributes its downward path
 * to its parent.
 *
 * When all children of a parent have been processed:
 *
 *     childCount[parent] == 0
 *
 * The parent's DP can now be calculated.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: CALCULATE CHILD COUNTS
 * ------------------------------------------------------------------------
 *
 * For every node i except root:
 *
 *     childCount[parent[i]]++
 *
 * Example:
 *
 *     parent = [-1, 0, 0, 1, 1, 2]
 *
 * Tree:
 *
 *                 0
 *                / \
 *               1   2
 *              / \   \
 *             3   4   5
 *
 * Child counts:
 *
 *     Node 0 = 2
 *     Node 1 = 2
 *     Node 2 = 1
 *     Node 3 = 0
 *     Node 4 = 0
 *     Node 5 = 0
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: INITIALIZE QUEUE WITH LEAVES
 * ------------------------------------------------------------------------
 *
 * Add every node with:
 *
 *     childCount[node] == 0
 *
 * Initial queue:
 *
 *     [3, 4, 5]
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: PROCESS LEAF NODES
 * ------------------------------------------------------------------------
 *
 * When processing node u:
 *
 *     1. All its children have already contributed to its DP.
 *
 *     2. Calculate:
 *
 *            longestDownward[u] = 1 + best1[u]
 *
 *     3. Calculate:
 *
 *            answer = max(answer, 1 + best1[u] + best2[u])
 *
 *     4. Propagate longestDownward[u] to its parent.
 *
 *     5. Decrement childCount[parent].
 *
 *     6. If childCount[parent] becomes zero, enqueue parent.
 *
 *
 * ------------------------------------------------------------------------
 * HOW DO WE PROPAGATE A CHILD PATH?
 * ------------------------------------------------------------------------
 *
 * Suppose:
 *
 *     parent = 0
 *
 *     child = 1
 *
 * We can connect child 1's downward path to parent 0 only if:
 *
 *     s[0] != s[1]
 *
 * If the characters differ:
 *
 *     candidate = longestDownward[1]
 *
 * Update the two largest downward paths stored at node 0.
 *
 * If the characters are equal:
 *
 *     Do not update the parent's best paths.
 *
 * Still decrement the parent's child count.
 *
 * Why?
 *
 * Even if a child cannot contribute to a valid path through its parent,
 * that child still needs to finish processing before the parent can
 * be calculated.
 *
 *
 * ------------------------------------------------------------------------
 * IMPORTANT: WHY IS THIS TOPOLOGICAL ORDERING?
 * ------------------------------------------------------------------------
 *
 * Every edge in the rooted tree points from parent to child.
 *
 * But our processing direction is:
 *
 *     Child -> Parent
 *
 * Leaves are initially ready.
 *
 * A parent becomes ready when all its children have been processed.
 *
 * This is equivalent to repeatedly removing nodes with zero remaining
 * children.
 *
 * It is a bottom-up topological processing order.
 *
 *
 * TIME COMPLEXITY:
 *
 *     O(n)
 *
 * Every node enters the queue once.
 *
 * Every node is processed once.
 *
 * Every parent relationship is processed once.
 *
 * SPACE COMPLEXITY:
 *
 *     O(n)
 *
 * We only need arrays and a queue.
 *
 *
 * ========================================================================
 * 12. APPROACH 3: FILTER VALID EDGES + TREE DIAMETER
 * ========================================================================
 *
 * This is a very interesting alternative graph interpretation.
 *
 * The original tree contains edges between parent and child nodes.
 *
 * A path is valid only when adjacent nodes have different characters.
 *
 * Therefore, we can remove every edge whose endpoints have equal
 * characters.
 *
 * Keep only edges satisfying:
 *
 *     s[u] != s[v]
 *
 *
 * WHAT HAPPENS TO THE ORIGINAL TREE?
 *
 * Removing edges from a tree cannot introduce cycles.
 *
 * The resulting graph is a FOREST:
 *
 *     A collection of disconnected trees.
 *
 *
 * IMPORTANT OBSERVATION:
 *
 * Every path in this filtered forest automatically satisfies
 * the different-adjacent-character condition.
 *
 * Conversely, every valid path in the original tree uses only
 * edges that remain in the filtered forest.
 *
 * Therefore:
 *
 *     Longest valid path in the original tree
 *
 *     =
 *
 *     Longest path in the resulting forest.
 *
 * But the longest path in a tree is its DIAMETER.
 *
 *
 * WHAT IS A TREE DIAMETER?
 *
 * The diameter of a tree is the longest shortest path between
 * any two nodes in that tree.
 *
 * For an unweighted tree, we can find its diameter using TWO BFS runs:
 *
 *     1. Start BFS from any node in the tree.
 *
 *        Find a farthest node A.
 *
 *     2. Start BFS from A.
 *
 *        The maximum distance found is the tree diameter in edges.
 *
 *
 * WHY TWO BFS RUNS?
 *
 * In a tree, starting from an arbitrary node and choosing a farthest
 * node gives one endpoint of a diameter.
 *
 * BFS from that endpoint reaches the opposite endpoint of a diameter.
 *
 * The resulting distance is the diameter.
 *
 *
 * IMPORTANT: OUR GRAPH IS A FOREST, NOT A SINGLE TREE.
 *
 * Therefore:
 *
 *     We must process every connected component separately.
 *
 * For each component:
 *
 *     1. Run BFS from an unvisited node to find a farthest node.
 *
 *     2. Run BFS from that farthest node to calculate the diameter.
 *
 *     3. Update the global maximum.
 *
 * The answer is:
 *
 *     maximum diameter in edges + 1
 *
 * because LeetCode asks for the number of nodes.
 *
 *
 * TIME COMPLEXITY:
 *
 * Building the filtered forest:
 *
 *     O(n)
 *
 * Each component is traversed twice.
 *
 * Across all components, the total number of vertices and edges
 * processed remains O(n).
 *
 * Total:
 *
 *     O(n)
 *
 * SPACE COMPLEXITY:
 *
 *     O(n)
 *
 *
 * WHEN IS THIS APPROACH USEFUL?
 *
 * This approach is particularly useful when a path must satisfy
 * a local condition on every edge.
 *
 * We can sometimes:
 *
 *     1. Remove invalid edges.
 *
 *     2. Obtain a forest.
 *
 *     3. Solve a standard tree problem on the remaining graph.
 *
 * It gives a different way to recognize the same problem.
 *
 *
 * ========================================================================
 * 13. APPROACH 4: RECURSIVE DFS + TREE DP
 * ========================================================================
 *
 * This is the most common textbook solution.
 *
 * Define:
 *
 *     dfs(u)
 *
 * Returns the longest valid downward path starting at node u.
 *
 *
 * ALGORITHM:
 *
 *     1. Recursively calculate dfs(child) for every child.
 *
 *     2. Ignore children with the same character as u.
 *
 *     3. Find the two longest valid child paths.
 *
 *     4. Update the global answer:
 *
 *            answer = max(answer, 1 + best1 + best2)
 *
 *     5. Return:
 *
 *            1 + best1
 *
 *
 * TIME COMPLEXITY:
 *
 *     O(n)
 *
 * SPACE COMPLEXITY:
 *
 *     O(n) for the tree and recursion stack.
 *
 *
 * WARNING:
 *
 * The tree can have a chain of 100,000 nodes.
 *
 * Recursive DFS may cause StackOverflowError in Java.
 *
 * The iterative versions are safer for the given constraints.
 *
 *
 * ========================================================================
 * 14. APPROACH COMPARISON
 * ========================================================================
 *
 * Approach                              Time       Space
 * ----------------------------------------------------------
 * Iterative postorder + tree DP         O(n)       O(n)
 *
 * Leaf-to-root Kahn DP                  O(n)       O(n)
 *
 * Filter valid edges + tree diameter    O(n)       O(n)
 *
 * Recursive DFS + tree DP               O(n)       O(n)
 *
 *
 * RECOMMENDATION:
 *
 *     1. Learn the two-longest-child-path DP first.
 *
 *     2. Use iterative postorder for a straightforward Java implementation.
 *
 *     3. Understand leaf-to-root Kahn processing as a useful way to
 *        perform bottom-up DP without recursion or adjacency lists.
 *
 *     4. Learn the filtered-forest diameter interpretation as an
 *        alternative graph insight.
 *
 *
 * ========================================================================
 * 15. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: Only one node
 *
 *     parent = [-1]
 *
 *     s = "a"
 *
 *     No edge exists.
 *
 *     Answer = 1.
 *
 *
 * CASE 2: All characters are the same
 *
 *     parent = [-1, 0, 0, 1, 1]
 *
 *     s = "aaaaa"
 *
 *     Every edge is invalid.
 *
 *     The longest valid path contains only one node.
 *
 *     Answer = 1.
 *
 *
 * CASE 3: Every adjacent pair has different characters
 *
 *     parent = [-1, 0, 1, 2]
 *
 *     s = "abcd"
 *
 *     Tree:
 *
 *         0(a) -> 1(b) -> 2(c) -> 3(d)
 *
 *     Entire tree is a valid path.
 *
 *     Answer = 4.
 *
 *
 * CASE 4: Optimal path passes through the root
 *
 *     parent = [-1, 0, 0]
 *
 *     s = "abc"
 *
 *     Path:
 *
 *         1(b) -> 0(a) -> 2(c)
 *
 *     Answer = 3.
 *
 *
 * CASE 5: Optimal path does not pass through root
 *
 *     parent = [-1, 0, 1, 1, 0]
 *
 *     s = "abcde"
 *
 *     Path:
 *
 *         2(c) -> 1(b) -> 3(d)
 *
 *     Answer = 3.
 *
 *     The root does not belong to this longest path.
 *
 *
 * CASE 6: A child has the same character as its parent, but its subtree
 *         contains a valid longest path.
 *
 *         0(a)
 *         |
 *         1(a)
 *        / \
 *      2(b) 3(c)
 *
 *     Edge 0-1 is invalid.
 *
 *     But:
 *
 *         2 -> 1 -> 3
 *
 *     is valid.
 *
 *     Answer = 3.
 *
 *
 * CASE 7: Multiple child paths have the same length.
 *
 *         0(a)
 *        / | \
 *      1(b) 2(c) 3(d)
 *
 *     Each child contributes a downward path of length 1.
 *
 *     The two largest values are:
 *
 *         best1 = 1
 *         best2 = 1
 *
 *     Answer = 3.
 *
 *
 * ========================================================================
 * 16. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a tree problem asks for:
 *
 *     - Longest path anywhere in a tree.
 *
 *     - A path that may pass through an internal node.
 *
 *     - A condition on adjacent nodes.
 *
 * Think about:
 *
 *     TREE DP + TWO LONGEST CHILD CONTRIBUTIONS.
 *
 *
 * THE CENTRAL DP:
 *
 *     longestDownward[u] = 1 + best1
 *
 *
 * THE CENTRAL PATH FORMULA:
 *
 *     pathThroughU = 1 + best1 + best2
 *
 *
 * CHARACTER CONDITION:
 *
 *     Only consider child v when:
 *
 *         s[u] != s[v]
 *
 *
 * GLOBAL ANSWER:
 *
 *     answer = max(pathThroughU) over every node.
 *
 *
 * THE MOST IMPORTANT DISTINCTION:
 *
 *     longestDownward[u]:
 *
 *         Can extend through only ONE child.
 *
 *     pathThroughU:
 *
 *         Can combine TWO different child branches through u.
 *
 * That distinction is the fundamental idea behind many tree-diameter
 * and longest-path DP problems.
 */


import java.util.ArrayList;
import java.util.List;


class Solution {


    /*
     * =====================================================================
     * APPROACH 1: ITERATIVE POSTORDER + TREE DP
     * =====================================================================
     *
     * RECOMMENDED SOLUTION
     *
     * Time Complexity:
     *
     *     O(n)
     *
     * Space Complexity:
     *
     *     O(n)
     *
     * Why this implementation?
     *
     *     - Avoids recursive DFS stack overflow.
     *
     *     - Uses bottom-up DP.
     *
     *     - Clearly demonstrates the two-longest-child-path idea.
     *
     *
     * LeetCode method:
     *
     *     longestPath(int[] parent, String s)
     */
    public int longestPath(int[] parent, String s) {

        int n = parent.length;


        /*
         * ---------------------------------------------------------------
         * EDGE CASE: ONLY ONE NODE
         * ---------------------------------------------------------------
         *
         * A single node itself forms a path of length 1.
         *
         * There are no adjacent characters to compare.
         */
        if (n == 1) {
            return 1;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD CHILDREN ADJACENCY LIST
         * ---------------------------------------------------------------
         *
         * The parent array gives:
         *
         *     parent[child] = parent node
         *
         * We need to know all children of each node.
         *
         * Therefore, build:
         *
         *     children[parent].add(child)
         *
         * Example:
         *
         *     parent = [-1, 0, 0, 1, 1, 2]
         *
         * Result:
         *
         *     children[0] = [1, 2]
         *
         *     children[1] = [3, 4]
         *
         *     children[2] = [5]
         *
         *     children[3] = []
         *
         *     children[4] = []
         *
         *     children[5] = []
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] children = new ArrayList[n];


        /*
         * Initialize an empty child list for every node.
         */
        for (int node = 0; node < n; node++) {

            children[node] = new ArrayList<>();
        }


        /*
         * Populate child relationships.
         *
         * Node 0 is the root, so skip it.
         */
        for (int node = 1; node < n; node++) {

            int parentNode = parent[node];

            children[parentNode].add(node);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: GENERATE ROOT-FIRST TRAVERSAL ORDER ITERATIVELY
         * ---------------------------------------------------------------
         *
         * We need to process children before parents.
         *
         * Instead of recursive postorder DFS, we:
         *
         *     1. Traverse from the root iteratively.
         *
         *     2. Store nodes in traversalOrder.
         *
         *     3. Process traversalOrder in reverse.
         *
         *
         * Why does reversing work?
         *
         * During root-first traversal, every parent is processed
         * before its children.
         *
         * Therefore, after reversing:
         *
         *     Every child appears before its parent.
         *
         * This gives us the required bottom-up order.
         *
         *
         * We use primitive int[] arrays for the stack and order
         * to avoid Integer boxing.
         */
        int[] traversalOrder = new int[n];

        int[] stack = new int[n];


        /*
         * Stack top.
         *
         * Initially, the root is the only node in the stack.
         */
        int stackSize = 0;

        stack[stackSize++] = 0;


        /*
         * Number of nodes added to traversalOrder.
         */
        int orderSize = 0;


        /*
         * Iterative DFS.
         *
         * Because this is a tree and we follow only parent -> child
         * relationships, there is no need for a visited array.
         */
        while (stackSize > 0) {

            /*
             * Pop the current node.
             */
            int currentNode = stack[--stackSize];


            /*
             * Save it in root-first traversal order.
             */
            traversalOrder[orderSize++] = currentNode;


            /*
             * Add every child to the stack.
             */
            for (int child : children[currentNode]) {

                stack[stackSize++] = child;
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE DOWNWARD DP
         * ---------------------------------------------------------------
         *
         * longestDownward[node]:
         *
         * Length of the longest valid path:
         *
         *     Starting at node.
         *
         *     Moving downward through at most one child branch.
         *
         *     Including node itself.
         *
         * We do not need to initialize this array explicitly.
         *
         * Values will be assigned as we process nodes in reverse order.
         */
        int[] longestDownward = new int[n];


        /*
         * The smallest possible valid path contains one node.
         */
        int longestValidPath = 1;


        /*
         * ---------------------------------------------------------------
         * STEP 4: PROCESS NODES IN REVERSE ORDER
         * ---------------------------------------------------------------
         *
         * Since every child appears after its parent in traversalOrder,
         * reversing the order ensures that every child is processed
         * before its parent.
         */
        for (int index = orderSize - 1;
             index >= 0;
             index--) {

            int currentNode = traversalOrder[index];


            /*
             * -----------------------------------------------------------
             * FIND THE TWO LONGEST VALID CHILD PATHS
             * -----------------------------------------------------------
             *
             * longestChildPath1:
             *
             *     Longest valid downward path among the current node's
             *     children.
             *
             * longestChildPath2:
             *
             *     Second-longest valid downward path among its children.
             *
             * Both values exclude currentNode itself.
             *
             * That is why we later add 1 for currentNode.
             */
            int longestChildPath1 = 0;

            int longestChildPath2 = 0;


            /*
             * Explore every child of currentNode.
             */
            for (int child : children[currentNode]) {


                /*
                 * -------------------------------------------------------
                 * CHECK THE ADJACENT CHARACTER CONDITION
                 * -------------------------------------------------------
                 *
                 * We can connect currentNode and child only if:
                 *
                 *     s[currentNode] != s[child]
                 *
                 * If the characters are equal:
                 *
                 *     This child cannot contribute to a path extending
                 *     through currentNode.
                 *
                 * IMPORTANT:
                 *
                 * The child has already been processed independently.
                 *
                 * Its subtree may still contain a valid longest path.
                 *
                 * We are only excluding the connection between
                 * currentNode and this particular child.
                 */
                if (s.charAt(currentNode) == s.charAt(child)) {

                    continue;
                }


                /*
                 * -------------------------------------------------------
                 * GET CHILD'S DOWNWARD PATH
                 * -------------------------------------------------------
                 *
                 * The child has already been processed because we are
                 * traversing in reverse root-first order.
                 *
                 * Therefore, longestDownward[child] is ready.
                 *
                 * This is the longest valid path starting at child
                 * and extending downward.
                 */
                int candidatePathLength = longestDownward[child];


                /*
                 * -------------------------------------------------------
                 * UPDATE THE TWO LARGEST CHILD PATHS
                 * -------------------------------------------------------
                 *
                 * We maintain:
                 *
                 *     longestChildPath1 >= longestChildPath2
                 *
                 *
                 * CASE 1:
                 *
                 * candidatePathLength is larger than the current best.
                 *
                 * The old best becomes the second best.
                 */
                if (candidatePathLength > longestChildPath1) {

                    longestChildPath2 = longestChildPath1;

                    longestChildPath1 = candidatePathLength;
                }


                /*
                 * CASE 2:
                 *
                 * candidatePathLength is not the largest, but it is
                 * larger than the current second-largest value.
                 */
                else if (candidatePathLength > longestChildPath2) {

                    longestChildPath2 = candidatePathLength;
                }
            }


            /*
             * -----------------------------------------------------------
             * STEP 5: CALCULATE LONGEST DOWNWARD PATH
             * -----------------------------------------------------------
             *
             * The best downward path:
             *
             *     currentNode -> best child path
             *
             * Its length is:
             *
             *     1 + longestChildPath1
             *
             * +1 represents currentNode itself.
             *
             * If no valid child exists:
             *
             *     longestChildPath1 = 0
             *
             *     longestDownward[currentNode] = 1
             */
            longestDownward[currentNode] =
                    1 + longestChildPath1;


            /*
             * -----------------------------------------------------------
             * STEP 6: CALCULATE THE BEST PATH PASSING THROUGH CURRENT NODE
             * -----------------------------------------------------------
             *
             * A complete path may enter currentNode through one child
             * subtree and leave through another child subtree.
             *
             * Therefore:
             *
             *     pathThroughCurrentNode =
             *
             *         longestChildPath1
             *
             *         + 1
             *
             *         + longestChildPath2
             *
             * Example:
             *
             *     longestChildPath1 = 4
             *     longestChildPath2 = 3
             *
             *     Current node contributes 1.
             *
             *     Total = 4 + 1 + 3 = 8
             *
             * If only one valid child exists:
             *
             *     longestChildPath2 = 0
             *
             * This formula still works.
             */
            int pathThroughCurrentNode =
                    longestChildPath1
                    + 1
                    + longestChildPath2;


            /*
             * -----------------------------------------------------------
             * STEP 7: UPDATE GLOBAL ANSWER
             * -----------------------------------------------------------
             *
             * The longest valid path might:
             *
             *     - Pass through the root.
             *
             *     - Pass through an internal node.
             *
             *     - Be completely inside a subtree.
             *
             * We consider every node as a possible turning point.
             */
            longestValidPath = Math.max(
                    longestValidPath,
                    pathThroughCurrentNode
            );
        }


        /*
         * Return the maximum number of nodes in any valid path.
         */
        return longestValidPath;
    }


    /*
     * =====================================================================
     * APPROACH 2: LEAF-TO-ROOT KAHN'S ALGORITHM
     * =====================================================================
     *
     * ANOTHER OPTIMAL ITERATIVE SOLUTION.
     *
     * Time Complexity:
     *
     *     O(n)
     *
     * Space Complexity:
     *
     *     O(n)
     *
     *
     * Interesting property:
     *
     * We do NOT need to build a children adjacency list.
     *
     * We already know the parent of every node.
     *
     * We can process leaves first and gradually move upward.
     *
     *
     * IMPORTANT ARRAYS:
     *
     *     remainingChildren[node]:
     *
     *         Number of children that have not yet been processed.
     *
     *     bestChildPath1[node]:
     *
     *         Longest valid downward path contributed by a processed child.
     *
     *     bestChildPath2[node]:
     *
     *         Second-longest valid downward path contributed by a
     *         different processed child.
     *
     *     longestDownward[node]:
     *
     *         Final longest downward path starting at this node.
     *
     *
     * PROCESSING ORDER:
     *
     *     Start with leaves.
     *
     *     After processing a child, update its parent.
     *
     *     When the parent's remaining child count reaches zero,
     *     process the parent.
     *
     * This guarantees bottom-up DP.
     */
    public int longestPathUsingLeafPruning(
            int[] parent,
            String s) {

        int n = parent.length;


        /*
         * One node forms a path of length one.
         */
        if (n == 1) {
            return 1;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: COUNT THE CHILDREN OF EVERY NODE
         * ---------------------------------------------------------------
         *
         * remainingChildren[node]:
         *
         * Number of direct children of node.
         *
         * Initially, all children are unprocessed.
         */
        int[] remainingChildren = new int[n];


        /*
         * Every node except root has exactly one parent.
         *
         * So each node increments its parent's child count.
         */
        for (int node = 1; node < n; node++) {

            int parentNode = parent[node];

            remainingChildren[parentNode]++;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE THE QUEUE WITH LEAVES
         * ---------------------------------------------------------------
         *
         * A leaf has no children:
         *
         *     remainingChildren[node] == 0
         *
         * Its downward path is immediately known:
         *
         *     longestDownward[node] = 1
         *
         * Add all leaves to the queue.
         */
        int[] queue = new int[n];

        int head = 0;

        int tail = 0;


        for (int node = 0; node < n; node++) {

            if (remainingChildren[node] == 0) {

                queue[tail++] = node;
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE TREE DP ARRAYS
         * ---------------------------------------------------------------
         *
         * bestChildPath1[node]:
         *
         * Longest valid path contributed by a child.
         *
         * bestChildPath2[node]:
         *
         * Second-longest valid path contributed by another child.
         *
         * longestDownward[node]:
         *
         * Final downward path starting at this node.
         */
        int[] bestChildPath1 = new int[n];

        int[] bestChildPath2 = new int[n];

        int[] longestDownward = new int[n];


        /*
         * The smallest valid path has one node.
         */
        int longestValidPath = 1;


        /*
         * ---------------------------------------------------------------
         * STEP 4: PROCESS LEAVES AND MOVE TOWARD ROOT
         * ---------------------------------------------------------------
         */
        while (head < tail) {

            /*
             * Remove the next node whose children have all been processed.
             */
            int currentNode = queue[head++];


            /*
             * -----------------------------------------------------------
             * CALCULATE CURRENT NODE'S DOWNWARD PATH
             * -----------------------------------------------------------
             *
             * All children have already propagated their contributions.
             *
             * Therefore:
             *
             *     longestDownward[currentNode] =
             *
             *         1 + bestChildPath1[currentNode]
             *
             * +1 represents currentNode itself.
             */
            longestDownward[currentNode] =
                    1 + bestChildPath1[currentNode];


            /*
             * -----------------------------------------------------------
             * CALCULATE PATH PASSING THROUGH CURRENT NODE
             * -----------------------------------------------------------
             *
             * Combine the two largest valid child paths through
             * currentNode.
             */
            int pathThroughCurrentNode =
                    1
                    + bestChildPath1[currentNode]
                    + bestChildPath2[currentNode];


            /*
             * Update the global answer.
             */
            longestValidPath = Math.max(
                    longestValidPath,
                    pathThroughCurrentNode
            );


            /*
             * -----------------------------------------------------------
             * STEP 5: PROPAGATE THE DOWNWARD PATH TO THE PARENT
             * -----------------------------------------------------------
             *
             * Since the tree is rooted at node 0:
             *
             *     parent[currentNode] = -1
             *
             * for the root.
             *
             * Every other node has a valid parent.
             */
            int parentNode = parent[currentNode];


            /*
             * If we are not processing the root, propagate to its parent.
             */
            if (parentNode != -1) {


                /*
                 * -------------------------------------------------------
                 * CHECK CHARACTER COMPATIBILITY
                 * -------------------------------------------------------
                 *
                 * We can connect the current node's downward path
                 * to its parent only when their characters differ.
                 */
                if (s.charAt(parentNode) != s.charAt(currentNode)) {

                    /*
                     * The current node contributes its entire
                     * longest downward path.
                     */
                    int candidatePathLength =
                            longestDownward[currentNode];


                    /*
                     * ---------------------------------------------------
                     * UPDATE THE PARENT'S TWO BEST CHILD PATHS
                     * ---------------------------------------------------
                     *
                     * We maintain:
                     *
                     *     bestChildPath1[parentNode]
                     *
                     *     bestChildPath2[parentNode]
                     *
                     * These values are updated as children are processed.
                     */
                    if (candidatePathLength
                            > bestChildPath1[parentNode]) {

                        /*
                         * Old best becomes second best.
                         */
                        bestChildPath2[parentNode] =
                                bestChildPath1[parentNode];


                        /*
                         * New candidate becomes best.
                         */
                        bestChildPath1[parentNode] =
                                candidatePathLength;
                    }

                    else if (candidatePathLength
                            > bestChildPath2[parentNode]) {

                        /*
                         * Candidate becomes second best.
                         */
                        bestChildPath2[parentNode] =
                                candidatePathLength;
                    }
                }


                /*
                 * -------------------------------------------------------
                 * STEP 6: MARK THIS CHILD AS PROCESSED
                 * -------------------------------------------------------
                 *
                 * IMPORTANT:
                 *
                 * We decrement remainingChildren[parentNode] even when
                 * the characters are equal.
                 *
                 * Why?
                 *
                 * The parent's DP can be calculated only after every
                 * child has been processed.
                 *
                 * A child with an invalid character connection still
                 * has a subtree whose DP must be calculated.
                 */
                remainingChildren[parentNode]--;


                /*
                 * -------------------------------------------------------
                 * STEP 7: CHECK WHETHER THE PARENT IS READY
                 * -------------------------------------------------------
                 *
                 * If no children remain:
                 *
                 *     All child contributions have been considered.
                 *
                 *     The parent's downward DP can now be calculated.
                 *
                 * Therefore, add the parent to the queue.
                 */
                if (remainingChildren[parentNode] == 0) {

                    queue[tail++] = parentNode;
                }
            }
        }


        /*
         * Every node has been processed.
         *
         * The maximum valid path has been calculated.
         */
        return longestValidPath;
    }


    /*
     * =====================================================================
     * APPROACH 3: FILTER VALID EDGES + TREE DIAMETER
     * =====================================================================
     *
     * ALTERNATIVE GRAPH INTERPRETATION.
     *
     * Time Complexity:
     *
     *     O(n)
     *
     * Space Complexity:
     *
     *     O(n)
     *
     *
     * CORE IDEA:
     *
     * Keep only edges whose endpoint characters are different.
     *
     *     s[u] != s[v]
     *
     * Removing edges from a tree produces a forest.
     *
     * Every path in this forest automatically satisfies the
     * different-adjacent-character condition.
     *
     * Therefore:
     *
     *     Longest valid path in original tree
     *
     *     =
     *
     *     Maximum diameter among the components of the filtered forest.
     *
     *
     * We use two BFS traversals per component to calculate its diameter.
     *
     * First BFS:
     *
     *     Find a farthest node from an arbitrary node.
     *
     * Second BFS:
     *
     *     Find the maximum distance from that farthest node.
     *
     *
     * Diameter is measured in edges.
     *
     * The problem asks for number of nodes:
     *
     *     answer = diameterInEdges + 1
     */
    public int longestPathUsingFilteredForestDiameter(
            int[] parent,
            String s) {

        int n = parent.length;


        /*
         * A single node forms a path of length one.
         */
        if (n == 1) {
            return 1;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD THE FILTERED FOREST
         * ---------------------------------------------------------------
         *
         * Original tree:
         *
         *     Parent <-> Child
         *
         * Keep the edge only if:
         *
         *     s[parent] != s[child]
         *
         * If characters are equal, remove the edge.
         *
         * Because the original graph is a tree, the remaining graph
         * is necessarily a forest.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] forest = new ArrayList[n];


        for (int node = 0; node < n; node++) {

            forest[node] = new ArrayList<>();
        }


        /*
         * Every non-root node has exactly one parent.
         */
        for (int node = 1; node < n; node++) {

            int parentNode = parent[node];


            /*
             * Keep only edges satisfying the character condition.
             */
            if (s.charAt(parentNode) != s.charAt(node)) {

                /*
                 * The filtered graph is undirected.
                 *
                 * Add both directions.
                 */
                forest[parentNode].add(node);

                forest[node].add(parentNode);
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE COMPONENT TRACKING
         * ---------------------------------------------------------------
         *
         * The filtered forest may contain multiple connected components.
         *
         * We need to calculate the diameter of every component.
         *
         * componentVisited ensures that we start from each component
         * only once.
         */
        boolean[] componentVisited = new boolean[n];


        /*
         * ---------------------------------------------------------------
         * STEP 3: REUSABLE BFS ARRAYS
         * ---------------------------------------------------------------
         *
         * We may execute two BFS runs per component.
         *
         * Avoid allocating and initializing a new visited[] array
         * for every BFS.
         *
         * Instead, use visitStamp[].
         *
         * visitStamp[node] == currentStamp:
         *
         *     The node was visited in the current BFS.
         *
         * Increment currentStamp for every BFS.
         *
         * This avoids repeatedly clearing arrays.
         */
        int[] visitStamp = new int[n];

        int[] distance = new int[n];


        /*
         * Reusable primitive BFS queue.
         */
        int[] queue = new int[n];


        /*
         * Unique BFS identifier.
         */
        int currentStamp = 0;


        /*
         * Maximum valid path length in nodes.
         */
        int longestValidPath = 1;


        /*
         * ---------------------------------------------------------------
         * STEP 4: PROCESS EVERY CONNECTED COMPONENT
         * ---------------------------------------------------------------
         *
         * Every unvisited node represents a new forest component.
         */
        for (int startNode = 0; startNode < n; startNode++) {


            /*
             * This node already belongs to a component we processed.
             */
            if (componentVisited[startNode]) {

                continue;
            }


            /*
             * -----------------------------------------------------------
             * FIRST BFS
             * -----------------------------------------------------------
             *
             * Start from any node in this component.
             *
             * Find a farthest node.
             *
             * Since the filtered component is a tree, this farthest
             * node is an endpoint of a diameter.
             *
             * Also mark every reached node as belonging to this
             * processed component.
             */
            BfsResult firstBfs = bfsFarthest(
                    startNode,
                    forest,
                    queue,
                    visitStamp,
                    distance,
                    ++currentStamp,
                    componentVisited
            );


            /*
             * One endpoint of the component's diameter.
             */
            int diameterEndpoint = firstBfs.farthestNode();


            /*
             * -----------------------------------------------------------
             * SECOND BFS
             * -----------------------------------------------------------
             *
             * Start from the farthest node obtained in the first BFS.
             *
             * The maximum distance found in this BFS is the diameter
             * of the component, measured in edges.
             */
            BfsResult secondBfs = bfsFarthest(
                    diameterEndpoint,
                    forest,
                    queue,
                    visitStamp,
                    distance,
                    ++currentStamp,
                    null
            );


            /*
             * Convert diameter in edges to path length in nodes.
             *
             * Example:
             *
             *     A -- B -- C
             *
             * Diameter in edges = 2.
             *
             * Number of nodes = 2 + 1 = 3.
             */
            int diameterInNodes =
                    secondBfs.distance() + 1;


            /*
             * Update the global answer.
             */
            longestValidPath = Math.max(
                    longestValidPath,
                    diameterInNodes
            );
        }


        return longestValidPath;
    }


    /*
     * BFS result:
     *
     *     farthestNode:
     *         Node farthest from the BFS starting node.
     *
     *     distance:
     *         Distance in edges from the starting node.
     *
     * Java record (Java 16+).
     */
    private record BfsResult(
            int farthestNode,
            int distance
    ) {
    }


    /*
     * =====================================================================
     * BFS HELPER FOR FOREST DIAMETER
     * =====================================================================
     *
     * Finds the farthest node from startNode in its connected component.
     *
     * Parameters:
     *
     *     componentVisited:
     *
     *         If non-null, mark all reached nodes as belonging to
     *         the current component.
     *
     *         We use this during the first BFS of each component.
     *
     *         During the second BFS, pass null.
     *
     *     visitStamp:
     *
     *         Reusable visited information.
     *
     *     currentStamp:
     *
     *         Unique identifier for this BFS.
     *
     *     distance:
     *
     *         Reusable distance array.
     *
     *     queue:
     *
     *         Reusable primitive BFS queue.
     *
     *
     * Time Complexity:
     *
     *     O(V_component + E_component)
     *
     * Space Complexity:
     *
     *     O(V)
     */
    private BfsResult bfsFarthest(
            int startNode,
            List<Integer>[] graph,
            int[] queue,
            int[] visitStamp,
            int[] distance,
            int currentStamp,
            boolean[] componentVisited) {


        /*
         * Initialize queue indexes.
         */
        int head = 0;

        int tail = 0;


        /*
         * Add the starting node.
         */
        queue[tail++] = startNode;


        /*
         * Mark the starting node as visited in this BFS.
         */
        visitStamp[startNode] = currentStamp;


        /*
         * Starting distance is zero edges.
         */
        distance[startNode] = 0;


        /*
         * Mark it as belonging to the component if this is the
         * first BFS for that component.
         */
        if (componentVisited != null) {

            componentVisited[startNode] = true;
        }


        /*
         * Initially, the starting node is the farthest node.
         */
        int farthestNode = startNode;

        int maximumDistance = 0;


        /*
         * Standard BFS.
         */
        while (head < tail) {

            int currentNode = queue[head++];


            /*
             * Explore every neighboring node.
             */
            for (int neighbor : graph[currentNode]) {


                /*
                 * Check whether neighbor has been visited in THIS BFS.
                 *
                 * A different BFS uses a different stamp value.
                 *
                 * So we do not need to clear visitStamp[] between runs.
                 */
                if (visitStamp[neighbor] == currentStamp) {

                    continue;
                }


                /*
                 * Mark neighbor visited in this BFS.
                 */
                visitStamp[neighbor] = currentStamp;


                /*
                 * Every edge has weight 1.
                 *
                 * Therefore:
                 *
                 *     distance[neighbor] =
                 *         distance[currentNode] + 1
                 */
                distance[neighbor] =
                        distance[currentNode] + 1;


                /*
                 * Mark this node as part of the component during
                 * the first BFS.
                 */
                if (componentVisited != null) {

                    componentVisited[neighbor] = true;
                }


                /*
                 * Add neighbor to the BFS queue.
                 */
                queue[tail++] = neighbor;


                /*
                 * Update the farthest node.
                 */
                if (distance[neighbor] > maximumDistance) {

                    maximumDistance = distance[neighbor];

                    farthestNode = neighbor;
                }
            }
        }


        return new BfsResult(
                farthestNode,
                maximumDistance
        );
    }


    /*
     * =====================================================================
     * APPROACH 4: RECURSIVE DFS + TREE DP
     * =====================================================================
     *
     * This is the standard recursive solution.
     *
     * It is easy to understand and directly expresses the DP recurrence.
     *
     * WARNING:
     *
     * n can be 100,000.
     *
     * A chain-shaped tree may produce recursion depth 100,000.
     *
     * Java may throw StackOverflowError.
     *
     * Use this implementation for learning, not as the preferred
     * submission for the maximum constraints.
     *
     *
     * Time Complexity:
     *
     *     O(n)
     *
     * Space Complexity:
     *
     *     O(n), including recursion stack.
     */
    private int recursiveLongestPathAnswer;


    public int longestPathUsingRecursiveDfs(
            int[] parent,
            String s) {

        int n = parent.length;


        /*
         * One node forms a path of length one.
         */
        if (n == 1) {

            return 1;
        }


        /*
         * Build the children adjacency list.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] children = new ArrayList[n];


        for (int node = 0; node < n; node++) {

            children[node] = new ArrayList<>();
        }


        for (int node = 1; node < n; node++) {

            children[parent[node]].add(node);
        }


        /*
         * Reset global result before starting DFS.
         *
         * This is important if the same Solution object is used
         * for multiple test cases.
         */
        recursiveLongestPathAnswer = 1;


        /*
         * Start recursive DFS from the root.
         *
         * The returned value is the longest downward path starting
         * from root.
         *
         * But the global answer tracks the longest path anywhere.
         */
        dfsLongestDownward(
                0,
                children,
                s
        );


        return recursiveLongestPathAnswer;
    }


    /*
     * Returns the longest valid downward path starting at currentNode.
     *
     * The returned path includes currentNode.
     */
    private int dfsLongestDownward(
            int currentNode,
            List<Integer>[] children,
            String s) {


        /*
         * Two longest valid downward paths among the children.
         */
        int longestChildPath1 = 0;

        int longestChildPath2 = 0;


        /*
         * Explore every child.
         */
        for (int child : children[currentNode]) {


            /*
             * Recursively calculate the child's best downward path.
             *
             * This is calculated even when the edge between currentNode
             * and child has equal characters.
             *
             * Why?
             *
             * The child's subtree may contain the globally longest path
             * even if it cannot connect to currentNode.
             */
            int childPathLength = dfsLongestDownward(
                    child,
                    children,
                    s
            );


            /*
             * We can connect the child's path to currentNode only
             * if their characters are different.
             */
            if (s.charAt(currentNode) == s.charAt(child)) {

                continue;
            }


            /*
             * Update the two largest child paths.
             */
            if (childPathLength > longestChildPath1) {

                longestChildPath2 = longestChildPath1;

                longestChildPath1 = childPathLength;
            }

            else if (childPathLength > longestChildPath2) {

                longestChildPath2 = childPathLength;
            }
        }


        /*
         * Longest path passing through currentNode.
         *
         * Combine:
         *
         *     Best child path 1
         *
         *     + currentNode
         *
         *     + Best child path 2
         */
        int pathThroughCurrentNode =
                longestChildPath1
                + 1
                + longestChildPath2;


        /*
         * Update the global answer.
         */
        recursiveLongestPathAnswer = Math.max(
                recursiveLongestPathAnswer,
                pathThroughCurrentNode
        );


        /*
         * Return only one branch to the parent.
         *
         * A parent cannot combine all branches from this node.
         *
         * It can extend through this node into at most one of its
         * child subtrees.
         *
         * Therefore:
         *
         *     Return 1 + longestChildPath1.
         */
        return 1 + longestChildPath1;
    }


    /*
     * =====================================================================
     * FINAL APPROACH COMPARISON
     * =====================================================================
     *
     * APPROACH 1:
     *
     *     Iterative Postorder + Tree DP
     *
     *     Time:
     *
     *         O(n)
     *
     *     Space:
     *
     *         O(n)
     *
     *     Best for understanding traditional bottom-up tree DP.
     *
     *
     * APPROACH 2:
     *
     *     Leaf-to-root Kahn's Algorithm
     *
     *     Time:
     *
     *         O(n)
     *
     *     Space:
     *
     *         O(n)
     *
     *     No adjacency list required.
     *
     *     Excellent iterative alternative.
     *
     *
     * APPROACH 3:
     *
     *     Filter Valid Edges + Tree Diameter
     *
     *     Time:
     *
     *         O(n)
     *
     *     Space:
     *
     *         O(n)
     *
     *     Useful graph interpretation:
     *
     *         Removing invalid edges creates a forest.
     *
     *         The answer is the maximum component diameter.
     *
     *
     * APPROACH 4:
     *
     *     Recursive DFS + Tree DP
     *
     *     Time:
     *
     *         O(n)
     *
     *     Space:
     *
     *         O(n)
     *
     *     Simple textbook implementation, but recursive depth can
     *     reach 100,000.
     *
     *
     * =====================================================================
     * FINAL RECOMMENDATION
     * =====================================================================
     *
     * For an interview:
     *
     * 1. Start with the observation that the longest path can pass
     *    through any node, not just the root.
     *
     * 2. Explain that a path passing through a node can use at most
     *    two child branches.
     *
     * 3. Maintain the two longest valid downward paths from children.
     *
     * 4. Use:
     *
     *        longestDownward[node] = 1 + best1
     *
     *        pathThroughNode = 1 + best1 + best2
     *
     * 5. Update a global maximum at every node.
     *
     * 6. Mention that recursive DFS can overflow the Java stack
     *    when n = 100,000.
     *
     * For the actual Java submission:
     *
     *     Use longestPath(), the iterative postorder implementation.
     *
     * The leaf-to-root Kahn implementation is another excellent
     * O(n) alternative.
     */
}
