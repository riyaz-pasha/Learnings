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
 * LeetCode 1203 - Sort Items by Groups Respecting Dependencies
 *
 * Difficulty: Hard
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given:
 *
 *     n
 *         Number of items, numbered from 0 to n - 1.
 *
 *     m
 *         Number of existing groups, numbered from 0 to m - 1.
 *
 *     group[i]
 *         Group to which item i belongs.
 *
 *         -1 means that item i does not belong to any group.
 *
 *     beforeItems[i]
 *         A list of items that must appear before item i.
 *
 * We need to return an ordering of all n items such that:
 *
 *     1. Every item appears exactly once.
 *
 *     2. Items belonging to the same group are next to each other.
 *
 *     3. If item u must appear before item v, u appears before v.
 *
 * Return an empty list if no valid ordering exists.
 *
 *
 * CONSTRAINTS:
 *
 *     1 <= m <= n <= 30,000
 *
 *     -1 <= group[i] < m
 *
 *     beforeItems[i] contains no duplicate items.
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * There are TWO independent requirements:
 *
 * REQUIREMENT 1: DEPENDENCY ORDER
 *
 *     If item A must appear before item B:
 *
 *         A must come before B.
 *
 * REQUIREMENT 2: GROUP CONTIGUITY
 *
 *     All items belonging to the same group must appear together.
 *
 *     We cannot split a group into multiple sections.
 *
 *
 * EXAMPLE 1:
 *
 *     n = 8
 *     m = 2
 *
 *     group = [-1, -1, 1, 0, 0, 1, 0, -1]
 *
 *     beforeItems = [
 *         [],
 *         [6],
 *         [5],
 *         [6],
 *         [3, 6],
 *         [],
 *         [],
 *         []
 *     ]
 *
 *
 * GROUP MEMBERSHIP:
 *
 *     Group 0:
 *         Items 3, 4, 6
 *
 *     Group 1:
 *         Items 2, 5
 *
 *     Ungrouped:
 *         Items 0, 1, 7
 *
 *
 * DEPENDENCIES:
 *
 *     beforeItems[1] = [6]
 *
 *         6 -> 1
 *
 *     beforeItems[2] = [5]
 *
 *         5 -> 2
 *
 *     beforeItems[3] = [6]
 *
 *         6 -> 3
 *
 *     beforeItems[4] = [3, 6]
 *
 *         3 -> 4
 *         6 -> 4
 *
 *
 * One valid answer:
 *
 *     [6, 3, 4, 1, 5, 2, 0, 7]
 *
 * Check group contiguity:
 *
 *     Group 0:
 *         [6, 3, 4]
 *
 *     Group 1:
 *         [5, 2]
 *
 *     Ungrouped item 1:
 *         [1]
 *
 *     Ungrouped item 0:
 *         [0]
 *
 *     Ungrouped item 7:
 *         [7]
 *
 * Check dependencies:
 *
 *     6 appears before 1.
 *     5 appears before 2.
 *     6 appears before 3.
 *     3 appears before 4.
 *     6 appears before 4.
 *
 * Every condition is satisfied.
 *
 *
 * ========================================================================
 * 2. WHY ORDINARY TOPOLOGICAL SORT IS NOT ENOUGH
 * ========================================================================
 *
 * The first thing we might think is:
 *
 *     Build a directed graph from beforeItems.
 *
 *     Run topological sort.
 *
 *     Return the resulting ordering.
 *
 * This is NOT sufficient.
 *
 *
 * EXAMPLE:
 *
 *     Group 0:
 *         A, B
 *
 *     Group 1:
 *         C
 *
 *     Dependencies:
 *
 *         A -> C
 *         C -> B
 *
 * The dependency graph is:
 *
 *         A -> C -> B
 *
 * A valid topological ordering is:
 *
 *     [A, C, B]
 *
 * But this violates group contiguity:
 *
 *     Group 0 has A and B.
 *
 *     They are separated by C.
 *
 * We cannot simply topologically sort all items and return the result.
 *
 *
 * IMPORTANT OBSERVATION:
 *
 * When items belonging to the same group must remain together,
 * the entire group must behave like a single block.
 *
 * We need to respect dependencies at TWO LEVELS:
 *
 *     1. BETWEEN GROUPS.
 *
 *     2. BETWEEN ITEMS INSIDE THE SAME GROUP.
 *
 * This leads to TWO TOPOLOGICAL SORTS.
 *
 *
 * ========================================================================
 * 3. THE CENTRAL IDEA: TWO-LEVEL TOPOLOGICAL SORT
 * ========================================================================
 *
 * We will build two separate directed graphs.
 *
 *
 * GRAPH 1: GROUP DEPENDENCY GRAPH
 * -------------------------------
 *
 * Nodes:
 *
 *     Groups.
 *
 * Edges:
 *
 *     Group A -> Group B
 *
 * Whenever an item in Group A must appear before an item in Group B.
 *
 * This determines the ordering of complete group blocks.
 *
 *
 * GRAPH 2: ITEM DEPENDENCY GRAPH
 * ------------------------------
 *
 * Nodes:
 *
 *     Individual items.
 *
 * Edges:
 *
 *     Item A -> Item B
 *
 * Only when A and B belong to the SAME group.
 *
 * This determines the ordering of items inside each group.
 *
 *
 * WHY DO WE IGNORE CROSS-GROUP ITEM EDGES IN THE ITEM GRAPH?
 *
 * Suppose:
 *
 *     Item A belongs to Group 0.
 *
 *     Item B belongs to Group 1.
 *
 *     A must appear before B.
 *
 * We already represent this dependency through:
 *
 *     Group 0 -> Group 1
 *
 * Once Group 0 is placed before Group 1, every item in Group 0
 * appears before every item in Group 1.
 *
 * Therefore, the original dependency A -> B is automatically satisfied.
 *
 * There is no need to keep this edge in the item-level graph.
 *
 *
 * FINAL PLAN:
 *
 *     1. Give every ungrouped item its own unique group.
 *
 *     2. Build the group dependency graph.
 *
 *     3. Build the item dependency graph using only same-group edges.
 *
 *     4. Topologically sort the group graph.
 *
 *     5. Topologically sort the item dependencies.
 *
 *     6. Put items into their respective groups in valid item order.
 *
 *     7. Concatenate groups in valid group order.
 *
 *
 * ========================================================================
 * 4. IMPORTANT: ASSIGN A UNIQUE GROUP TO EVERY UNGROUPED ITEM
 * ========================================================================
 *
 * This is one of the most important details of the problem.
 *
 * Suppose:
 *
 *     group = [0, -1, 0, -1, 1]
 *
 * Existing groups:
 *
 *     Group 0 -> Items 0, 2
 *     Group 1 -> Item 4
 *
 * Items 1 and 3 are ungrouped.
 *
 * A common mistake is to leave both items with group = -1.
 *
 * Then our algorithm might treat them as belonging to the same group.
 *
 * But they do NOT belong to a shared group.
 *
 * They should be treated independently.
 *
 * Therefore, assign each ungrouped item its own new group.
 *
 * Original:
 *
 *     group = [0, -1, 0, -1, 1]
 *
 * Normalized:
 *
 *     group = [0, 2, 0, 3, 1]
 *
 * Now:
 *
 *     Group 0 -> Items 0, 2
 *     Group 1 -> Item 4
 *     Group 2 -> Item 1
 *     Group 3 -> Item 3
 *
 *
 * HOW MANY GROUPS DO WE HAVE?
 *
 * Initially:
 *
 *     m groups.
 *
 * Let:
 *
 *     ungroupedCount = Number of items whose group is -1.
 *
 * After normalization:
 *
 *     totalGroups = m + ungroupedCount
 *
 * Since ungroupedCount <= n:
 *
 *     totalGroups <= m + n
 *
 *
 * WHY DOES THIS WORK?
 *
 * Every item is now assigned to exactly one group.
 *
 * Items with the same original group still share a group ID.
 *
 * Every originally ungrouped item has a unique group ID.
 *
 * This makes group contiguity easy to enforce:
 *
 *     Sort groups.
 *
 *     Then append all items belonging to each group together.
 *
 *
 * ========================================================================
 * 5. BUILDING THE TWO GRAPHS
 * ========================================================================
 *
 * Let's understand precisely how dependencies are represented.
 *
 * Suppose:
 *
 *     group[item 0] = 0
 *     group[item 1] = 0
 *     group[item 2] = 1
 *     group[item 3] = 1
 *
 * Dependency:
 *
 *     Item 0 must appear before Item 2.
 *
 * Since they belong to different groups:
 *
 *     Group 0 -> Group 1
 *
 * Add this edge to the GROUP graph.
 *
 * We do NOT add this edge to the ITEM graph.
 *
 *
 * Another dependency:
 *
 *     Item 2 must appear before Item 3.
 *
 * Both belong to Group 1.
 *
 * Therefore:
 *
 *     Item 2 -> Item 3
 *
 * Add this edge to the ITEM graph.
 *
 * No group-level edge is required because both items are already
 * inside the same group.
 *
 *
 * GENERAL RULE:
 *
 * For every dependency:
 *
 *     previousItem -> currentItem
 *
 * Let:
 *
 *     previousGroup = group[previousItem]
 *
 *     currentGroup = group[currentItem]
 *
 * CASE 1: SAME GROUP
 *
 *     previousGroup == currentGroup
 *
 *     Add:
 *
 *         itemGraph[previousItem].add(currentItem)
 *
 *     Increment:
 *
 *         itemIndegree[currentItem]++
 *
 *
 * CASE 2: DIFFERENT GROUPS
 *
 *     previousGroup != currentGroup
 *
 *     Add:
 *
 *         groupGraph[previousGroup].add(currentGroup)
 *
 *     Increment:
 *
 *         groupIndegree[currentGroup]++
 *
 *
 * ========================================================================
 * 6. WHY DOES A CROSS-GROUP DEPENDENCY BECOME A GROUP EDGE?
 * ========================================================================
 *
 * This deserves special attention.
 *
 * Suppose:
 *
 *     Group A contains:
 *
 *         A1, A2
 *
 *     Group B contains:
 *
 *         B1, B2
 *
 * And we have:
 *
 *     A1 -> B1
 *
 * Because all items of a group must be contiguous, the output cannot
 * interleave Group A and Group B.
 *
 * Possible block orders:
 *
 *     A1, A2, B1, B2
 *
 * OR:
 *
 *     B1, B2, A1, A2
 *
 * The second ordering violates A1 -> B1.
 *
 * Therefore, Group A must appear entirely before Group B.
 *
 * So we add:
 *
 *     Group A -> Group B
 *
 * This is not merely an optimization.
 *
 * It is a necessary consequence of group contiguity.
 *
 *
 * ========================================================================
 * 7. WHY CAN THE TWO TOPOLOGICAL SORTS BE DONE INDEPENDENTLY?
 * ========================================================================
 *
 * We have two different sets of constraints:
 *
 *     Group ordering constraints.
 *
 *     Item ordering constraints inside groups.
 *
 * Cross-group dependencies are already represented by group edges.
 *
 * Same-group dependencies are represented by item edges.
 *
 * Therefore:
 *
 *     A valid group ordering satisfies every cross-group dependency.
 *
 *     A valid item ordering inside each group satisfies every
 *     same-group dependency.
 *
 * Combining these orderings gives a valid complete ordering.
 *
 *
 * IMPORTANT CONSEQUENCE:
 *
 * If either graph contains a directed cycle:
 *
 *     No valid answer exists.
 *
 * There are two possible types of impossible dependency:
 *
 *     1. A cycle between groups.
 *
 *     2. A cycle between items within the same group.
 *
 * We must detect both.
 *
 *
 * ========================================================================
 * 8. APPROACH 1: TWO-LEVEL KAHN'S ALGORITHM
 * ========================================================================
 *
 * THIS IS THE RECOMMENDED SOLUTION.
 *
 * We use Kahn's algorithm for both levels.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: NORMALIZE GROUP IDS
 * ------------------------------------------------------------------------
 *
 * For every item:
 *
 *     If group[i] == -1:
 *
 *         group[i] = totalGroups
 *
 *         totalGroups++
 *
 * After this step, every item has a valid group ID.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: BUILD THE ADJACENCY LISTS
 * ------------------------------------------------------------------------
 *
 * Create:
 *
 *     groupGraph
 *
 *     itemGraph
 *
 *     groupIndegree
 *
 *     itemIndegree
 *
 *     itemsByGroup
 *
 *
 * itemsByGroup[groupId]:
 *
 *     All items belonging to a particular group.
 *
 * This helps us collect the items after ordering them.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: PROCESS BEFOREITEMS
 * ------------------------------------------------------------------------
 *
 * For every item:
 *
 *     currentItem = i
 *
 *     For every previousItem in beforeItems[i]:
 *
 *         If group[previousItem] == group[currentItem]:
 *
 *             Add previousItem -> currentItem to itemGraph.
 *
 *         Otherwise:
 *
 *             Add group[previousItem] -> group[currentItem]
 *             to groupGraph.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: TOPOLOGICALLY SORT THE GROUP GRAPH
 * ------------------------------------------------------------------------
 *
 * Run Kahn's algorithm on:
 *
 *     groupGraph
 *
 * Number of nodes:
 *
 *     totalGroups
 *
 * If fewer than totalGroups are processed:
 *
 *     A group-level dependency cycle exists.
 *
 *     Return empty list.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 5: TOPOLOGICALLY SORT ITEMS
 * ------------------------------------------------------------------------
 *
 * We need to respect only same-group item dependencies.
 *
 * There are two valid ways to do this.
 *
 * VARIANT A:
 *
 *     Topologically sort items separately inside each group.
 *
 * VARIANT B:
 *
 *     Topologically sort the entire item graph, then collect the
 *     items of each group while preserving their relative order.
 *
 * Both work because itemGraph contains edges only between items
 * belonging to the same group.
 *
 * We will implement Variant A as the primary solution because it
 * makes the two-level organization explicit.
 *
 *
 * For each group:
 *
 *     1. Add all its items with itemIndegree == 0 to a queue.
 *
 *     2. Process the queue using Kahn's algorithm.
 *
 *     3. Append processed items to that group's ordering.
 *
 *     4. If processed item count != group size:
 *
 *            A cycle exists within this group.
 *
 *            Return empty list.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 6: COMBINE GROUP ORDERINGS
 * ------------------------------------------------------------------------
 *
 * We now have:
 *
 *     groupOrder:
 *
 *         Valid ordering of groups.
 *
 *     orderedItemsByGroup:
 *
 *         Valid ordering of items inside every group.
 *
 * Simply append:
 *
 *     orderedItemsByGroup[groupOrder[0]]
 *
 *     orderedItemsByGroup[groupOrder[1]]
 *
 *     ...
 *
 * This guarantees that:
 *
 *     - Every group appears as one contiguous block.
 *
 *     - Every cross-group dependency is satisfied.
 *
 *     - Every same-group dependency is satisfied.
 *
 *
 * ========================================================================
 * 9. DRY RUN - EXAMPLE 1
 * ========================================================================
 *
 * Input:
 *
 *     n = 8
 *     m = 2
 *
 *     group = [-1, -1, 1, 0, 0, 1, 0, -1]
 *
 *     beforeItems = [
 *         [],
 *         [6],
 *         [5],
 *         [6],
 *         [3, 6],
 *         [],
 *         [],
 *         []
 *     ]
 *
 *
 * STEP 1: NORMALIZE GROUP IDS
 *
 * Initially:
 *
 *     Group IDs: 0, 1
 *
 * Item 0 has group -1:
 *
 *     Assign Group 2.
 *
 * Item 1 has group -1:
 *
 *     Assign Group 3.
 *
 * Item 7 has group -1:
 *
 *     Assign Group 4.
 *
 * Normalized group array:
 *
 *     [2, 3, 1, 0, 0, 1, 0, 4]
 *
 * Total groups:
 *
 *     5
 *
 *
 * STEP 2: COLLECT ITEMS BY GROUP
 *
 *     Group 0 -> [3, 4, 6]
 *
 *     Group 1 -> [2, 5]
 *
 *     Group 2 -> [0]
 *
 *     Group 3 -> [1]
 *
 *     Group 4 -> [7]
 *
 *
 * STEP 3: BUILD DEPENDENCY GRAPHS
 *
 * Process dependency:
 *
 *     6 -> 1
 *
 *     Group 6 = 0
 *     Group 1 = 3
 *
 * Different groups:
 *
 *     Add Group 0 -> Group 3.
 *
 *
 * Process dependency:
 *
 *     5 -> 2
 *
 *     Group 5 = 1
 *     Group 2 = 1
 *
 * Same group:
 *
 *     Add Item 5 -> Item 2.
 *
 *
 * Process dependency:
 *
 *     6 -> 3
 *
 *     Group 6 = 0
 *     Group 3 = 0
 *
 * Same group:
 *
 *     Add Item 6 -> Item 3.
 *
 *
 * Process dependency:
 *
 *     3 -> 4
 *
 *     Same group:
 *
 *     Add Item 3 -> Item 4.
 *
 *
 * Process dependency:
 *
 *     6 -> 4
 *
 *     Same group:
 *
 *     Add Item 6 -> Item 4.
 *
 *
 * GROUP GRAPH:
 *
 *     Group 0 -> Group 3
 *
 *
 * ITEM GRAPH:
 *
 *     6 -> 3
 *
 *     3 -> 4
 *
 *     6 -> 4
 *
 *     5 -> 2
 *
 *
 * STEP 4: TOPOLOGICAL SORT GROUPS
 *
 * One valid group ordering:
 *
 *     [0, 1, 2, 3, 4]
 *
 * Group 0 must appear before Group 3.
 *
 * Other groups have no ordering constraints.
 *
 *
 * STEP 5: TOPOLOGICAL SORT ITEMS WITHIN EACH GROUP
 *
 * Group 0:
 *
 *     Items = [3, 4, 6]
 *
 * Dependencies:
 *
 *     6 -> 3
 *
 *     3 -> 4
 *
 *     6 -> 4
 *
 * Valid ordering:
 *
 *     [6, 3, 4]
 *
 *
 * Group 1:
 *
 *     Items = [2, 5]
 *
 * Dependency:
 *
 *     5 -> 2
 *
 * Valid ordering:
 *
 *     [5, 2]
 *
 *
 * Group 2:
 *
 *     [0]
 *
 * Group 3:
 *
 *     [1]
 *
 * Group 4:
 *
 *     [7]
 *
 *
 * STEP 6: COMBINE GROUPS
 *
 * Group order:
 *
 *     [0, 1, 2, 3, 4]
 *
 * Append:
 *
 *     Group 0 -> [6, 3, 4]
 *
 *     Group 1 -> [5, 2]
 *
 *     Group 2 -> [0]
 *
 *     Group 3 -> [1]
 *
 *     Group 4 -> [7]
 *
 *
 * FINAL ANSWER:
 *
 *     [6, 3, 4, 5, 2, 0, 1, 7]
 *
 * This differs from the example output, but it is also valid.
 *
 *
 * ========================================================================
 * 10. WHY EXAMPLE 2 RETURNS AN EMPTY LIST
 * ========================================================================
 *
 * Example 2 changes the dependencies so that:
 *
 *     beforeItems[3] = [6]
 *
 *     beforeItems[4] = [3]
 *
 *     beforeItems[6] = [4]
 *
 * The corresponding dependencies are:
 *
 *     6 -> 3
 *
 *     3 -> 4
 *
 *     4 -> 6
 *
 * All these items belong to Group 0.
 *
 * Therefore, the item graph contains:
 *
 *     6 -> 3 -> 4 -> 6
 *
 * This is a directed cycle.
 *
 * No valid ordering exists inside Group 0.
 *
 * During Kahn's algorithm, none of these three items can be processed
 * because each has an unresolved prerequisite.
 *
 * The processed item count will be less than the number of items
 * in Group 0.
 *
 * Therefore, return an empty list.
 *
 *
 * ========================================================================
 * 11. WHY DOES THE SOLUTION WORK?
 * ========================================================================
 *
 * We can prove correctness by considering the two types of dependencies.
 *
 *
 * PART A: CROSS-GROUP DEPENDENCIES
 *
 * Suppose item u belongs to Group A and item v belongs to Group B,
 * where A != B.
 *
 * If u must appear before v, we add:
 *
 *     A -> B
 *
 * The group topological ordering guarantees that the entire block
 * of Group A appears before the entire block of Group B.
 *
 * Therefore, u appears before v.
 *
 *
 * PART B: SAME-GROUP DEPENDENCIES
 *
 * Suppose u and v belong to the same group.
 *
 * If u must appear before v, we add:
 *
 *     u -> v
 *
 * The item-level topological ordering guarantees that u appears
 * before v inside their group block.
 *
 *
 * PART C: GROUP CONTIGUITY
 *
 * We append all items of one group together before appending
 * the next group.
 *
 * Therefore, every group's items are contiguous.
 *
 *
 * PART D: EVERY ITEM APPEARS EXACTLY ONCE
 *
 * Every item is assigned to exactly one normalized group.
 *
 * itemsByGroup stores every item exactly once.
 *
 * Each group ordering processes every item exactly once if no cycle exists.
 *
 * Therefore, the final list contains every item exactly once.
 *
 *
 * PART E: IMPOSSIBLE CASES
 *
 * If the group graph contains a cycle:
 *
 *     No group ordering can satisfy every cross-group dependency.
 *
 * If an item graph contains a cycle:
 *
 *     No ordering inside that group can satisfy every internal dependency.
 *
 * Therefore, returning an empty list is correct in either case.
 *
 *
 * ========================================================================
 * 12. APPROACH 2: GLOBAL ITEM TOPOLOGICAL SORT + GROUP BUCKETING
 * ========================================================================
 *
 * This is a useful alternative implementation.
 *
 * The key observation:
 *
 *     The item graph contains ONLY same-group dependencies.
 *
 * Therefore, we can topologically sort ALL items together.
 *
 * The resulting global item order respects every dependency within
 * each individual group.
 *
 * We then bucket items by group while preserving their relative order.
 *
 *
 * ALGORITHM:
 *
 *     1. Normalize group IDs.
 *
 *     2. Build the group graph.
 *
 *     3. Build the item graph using only same-group edges.
 *
 *     4. Topologically sort the group graph.
 *
 *     5. Topologically sort the entire item graph.
 *
 *     6. Traverse the item topological order:
 *
 *            Add each item to its group bucket.
 *
 *     7. Traverse groupOrder:
 *
 *            Append the corresponding group bucket to the result.
 *
 *
 * WHY DOES THIS WORK?
 *
 * Consider:
 *
 *     Group A:
 *         A1, A2, A3
 *
 *     Group B:
 *         B1, B2
 *
 * Item dependencies:
 *
 *     A1 -> A3
 *
 *     B1 -> B2
 *
 * The global item graph contains:
 *
 *     A1 -> A3
 *
 *     B1 -> B2
 *
 * One valid global topological ordering could be:
 *
 *     [B1, A1, B2, A3, A2]
 *
 * Bucket by group:
 *
 *     Group A:
 *         [A1, A3, A2]
 *
 *     Group B:
 *         [B1, B2]
 *
 * Each bucket preserves the relative order from the global
 * topological ordering.
 *
 * All internal dependencies remain valid.
 *
 * Then append buckets using groupOrder.
 *
 *
 * COMPLEXITY:
 *
 * Same as Approach 1:
 *
 *     Time:  O(n + totalGroups + E)
 *
 *     Space: O(n + totalGroups + E)
 *
 * This approach uses one item-level topological sort instead of
 * running a separate item-level Kahn traversal for each group.
 *
 * Both approaches are correct.
 *
 *
 * ========================================================================
 * 13. WHY NOT JUST TOPOLOGICALLY SORT ALL ITEM DEPENDENCIES?
 * ========================================================================
 *
 * Suppose:
 *
 *     Group 0:
 *         A, B
 *
 *     Group 1:
 *         C
 *
 * Dependencies:
 *
 *     A -> C
 *     C -> B
 *
 * A normal item-level topological sort produces:
 *
 *     [A, C, B]
 *
 * This is dependency-valid but group-invalid.
 *
 * The group graph would contain:
 *
 *     Group 0 -> Group 1
 *
 *     Group 1 -> Group 0
 *
 * This is a cycle.
 *
 * Therefore, no valid group-contiguous ordering exists.
 *
 * The two-level model detects this impossibility.
 *
 *
 * ========================================================================
 * 14. WHY NOT USE UNION-FIND?
 * ========================================================================
 *
 * Union-Find is useful for:
 *
 *     - Connected components.
 *     - Undirected cycle detection.
 *     - Connectivity queries.
 *
 * This problem requires directed ordering constraints.
 *
 * We need:
 *
 *     A before B.
 *
 * Union-Find does not generate a valid dependency ordering.
 *
 * Topological sorting is the appropriate algorithm.
 *
 *
 * ========================================================================
 * 15. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     N = Number of items.
 *
 *     M = Number of original groups.
 *
 *     E = Total number of entries in beforeItems.
 *
 *     G = Number of groups after assigning unique groups to ungrouped items.
 *
 *     G <= M + N
 *
 *
 * GROUP NORMALIZATION:
 *
 *     Visit every item once.
 *
 *     O(N)
 *
 *
 * BUILD itemsByGroup:
 *
 *     Add every item to exactly one group.
 *
 *     O(N)
 *
 *
 * BUILD BOTH GRAPHS:
 *
 *     Process every dependency once.
 *
 *     O(E)
 *
 *
 * GROUP TOPOLOGICAL SORT:
 *
 *     O(G + E_cross)
 *
 *
 * ITEM TOPOLOGICAL SORT:
 *
 *     O(N + E_same)
 *
 *
 * COMBINE RESULTS:
 *
 *     Every group and every item is processed once.
 *
 *     O(G + N)
 *
 *
 * TOTAL TIME:
 *
 *     O(N + G + E)
 *
 * Since G <= M + N:
 *
 *     O(N + M + E)
 *
 *
 * SPACE:
 *
 *     Group graph:
 *
 *         O(G + E_cross)
 *
 *     Item graph:
 *
 *         O(N + E_same)
 *
 *     itemsByGroup:
 *
 *         O(G + N)
 *
 *     Indegree arrays:
 *
 *         O(G + N)
 *
 *     Queues and output:
 *
 *         O(G + N)
 *
 * TOTAL SPACE:
 *
 *     O(N + G + E)
 *
 *     O(N + M + E)
 *
 * We do not use recursion, so there is no stack-overflow risk for
 * n = 30,000.
 *
 *
 * ========================================================================
 * 16. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: Every item is ungrouped.
 *
 *     group = [-1, -1, -1]
 *
 * Each item receives its own group.
 *
 * There are no shared-group contiguity constraints.
 *
 * We simply need to respect item dependencies.
 *
 *
 * CASE 2: Every item belongs to the same group.
 *
 *     group = [0, 0, 0]
 *
 * There is only one group.
 *
 * The group graph has no edges.
 *
 * We only need a topological ordering of the item graph.
 *
 *
 * CASE 3: No dependencies.
 *
 * Every item can appear in any order as long as group members
 * remain together.
 *
 *
 * CASE 4: Cycle inside one group.
 *
 * Return an empty list.
 *
 *
 * CASE 5: Cycle between groups.
 *
 * Return an empty list.
 *
 *
 * CASE 6: An empty original group.
 *
 * An original group may contain no items.
 *
 * It becomes an isolated group node.
 *
 * It does not affect the final output because its item bucket is empty.
 *
 *
 * CASE 7: Multiple dependencies between the same pair of groups.
 *
 * Different item dependencies may produce the same group edge:
 *
 *     Group A -> Group B
 *
 * We may store this edge multiple times.
 *
 * This is still correct as long as:
 *
 *     - We increment indegree for every stored edge.
 *
 *     - We decrement indegree for every stored edge.
 *
 * An alternative is to deduplicate group edges using sets.
 *
 * Deduplication is not required for correctness.
 *
 *
 * ========================================================================
 * 17. APPROACH COMPARISON
 * ========================================================================
 *
 * Approach                              Time Complexity
 * -------------------------------------------------------------
 * Two-level Kahn (per-group items)       O(N + G + E)
 *
 * Global item topo + group bucketing     O(N + G + E)
 *
 * Two-level DFS                          O(N + G + E)
 *
 *
 * RECOMMENDATION:
 *
 *     Use two-level Kahn's algorithm.
 *
 *     It is iterative, handles cycles naturally, and is efficient.
 *
 *     Understand global item topological sorting + bucketing as
 *     an equally valid alternative.
 *
 *
 * ========================================================================
 * 18. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a problem requires:
 *
 *     - Items to satisfy directed dependencies.
 *
 *     - Items belonging to the same group to stay together.
 *
 * Think:
 *
 *     TWO-LEVEL TOPOLOGICAL SORTING.
 *
 *
 * FIRST:
 *
 *     Give every ungrouped item a unique group.
 *
 *
 * SECOND:
 *
 *     For every dependency u -> v:
 *
 *         If group[u] == group[v]:
 *
 *             Add an item-level edge u -> v.
 *
 *         Otherwise:
 *
 *             Add a group-level edge group[u] -> group[v].
 *
 *
 * THIRD:
 *
 *     Topologically sort the group graph.
 *
 *     Topologically sort the item dependencies.
 *
 *
 * FOURTH:
 *
 *     Append items group by group in group topological order.
 *
 *
 * If either graph contains a cycle:
 *
 *     Return an empty list.
 *
 *
 * COMPLEXITY:
 *
 *     Time:  O(n + m + E)
 *
 *     Space: O(n + m + E)
 *
 * This is the standard optimal approach for the problem.
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;


class Solution {


    /*
     * =====================================================================
     * APPROACH 1: TWO-LEVEL KAHN'S ALGORITHM
     * =====================================================================
     *
     * RECOMMENDED SOLUTION.
     *
     * We perform:
     *
     *     1. Topological sort of groups.
     *
     *     2. Topological sort of items inside each group.
     *
     *     3. Concatenate the groups in their valid order.
     *
     *
     * Time Complexity:
     *
     *     O(n + totalGroups + E)
     *
     * Space Complexity:
     *
     *     O(n + totalGroups + E)
     *
     *
     * LeetCode method:
     *
     *     sortItems(
     *         int n,
     *         int m,
     *         int[] group,
     *         List<List<Integer>> beforeItems
     *     )
     */
    public List<Integer> sortItems(
            int n,
            int m,
            int[] group,
            List<List<Integer>> beforeItems) {


        /*
         * ---------------------------------------------------------------
         * STEP 1: NORMALIZE GROUP IDS
         * ---------------------------------------------------------------
         *
         * Every originally ungrouped item (group[i] == -1) receives
         * its own unique group ID.
         *
         * Why?
         *
         * Two ungrouped items do not belong to the same group.
         *
         * We must not treat all -1 values as one shared group.
         *
         * Example:
         *
         *     Original:
         *
         *         group = [0, -1, 0, -1, 1]
         *
         *     Normalized:
         *
         *         group = [0, 2, 0, 3, 1]
         *
         * Initially, valid group IDs are:
         *
         *     0, 1, ..., m - 1
         *
         * New group IDs start from m.
         *
         * We clone the input array to avoid modifying the caller's array.
         */
        int[] normalizedGroup = group.clone();

        /*
         * Number of groups after assigning unique groups to ungrouped items.
         */
        int totalGroups = m;


        for (int item = 0; item < n; item++) {

            if (normalizedGroup[item] == -1) {

                normalizedGroup[item] = totalGroups;

                totalGroups++;
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE GROUP GRAPH
         * ---------------------------------------------------------------
         *
         * groupGraph[groupA] contains every group that must appear
         * AFTER groupA.
         *
         * For a dependency:
         *
         *     Item A -> Item B
         *
         * If A and B belong to different groups:
         *
         *     groupGraph[groupA].add(groupB)
         *
         * This ensures the entire Group A block appears before Group B.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] groupGraph = new ArrayList[totalGroups];


        for (int groupId = 0;
             groupId < totalGroups;
             groupId++) {

            groupGraph[groupId] = new ArrayList<>();
        }


        /*
         * groupIndegree[groupId]:
         *
         * Number of distinct dependency edges entering this group
         * in the constructed graph.
         *
         * Note:
         *
         * We may store duplicate group-to-group edges when different
         * item dependencies produce the same group dependency.
         *
         * This is perfectly valid as long as every inserted edge
         * increments indegree and is later decremented exactly once.
         */
        int[] groupIndegree = new int[totalGroups];


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE ITEM GRAPH
         * ---------------------------------------------------------------
         *
         * itemGraph[itemA] contains every item that must appear
         * AFTER itemA INSIDE THE SAME GROUP.
         *
         * We intentionally exclude cross-group item dependencies.
         *
         * They are already represented in groupGraph.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] itemGraph = new ArrayList[n];


        for (int item = 0; item < n; item++) {

            itemGraph[item] = new ArrayList<>();
        }


        /*
         * itemIndegree[item]:
         *
         * Number of same-group item dependencies that must be
         * satisfied before this item can be processed.
         */
        int[] itemIndegree = new int[n];


        /*
         * ---------------------------------------------------------------
         * STEP 4: COLLECT ITEMS BY GROUP
         * ---------------------------------------------------------------
         *
         * itemsByGroup[groupId]:
         *
         * All items belonging to the specified group.
         *
         * This is useful when we later topologically sort items
         * inside each group.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] itemsByGroup = new ArrayList[totalGroups];


        for (int groupId = 0;
             groupId < totalGroups;
             groupId++) {

            itemsByGroup[groupId] = new ArrayList<>();
        }


        /*
         * Every item belongs to exactly one normalized group.
         *
         * Add each item to its corresponding group.
         */
        for (int item = 0; item < n; item++) {

            int groupId = normalizedGroup[item];

            itemsByGroup[groupId].add(item);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 5: BUILD BOTH DEPENDENCY GRAPHS
         * ---------------------------------------------------------------
         *
         * beforeItems[currentItem] contains every item that must
         * appear before currentItem.
         *
         * Therefore, for every previousItem:
         *
         *     previousItem -> currentItem
         *
         * We decide whether to add this dependency to:
         *
         *     - itemGraph
         *     - groupGraph
         *
         * depending on group membership.
         */
        for (int currentItem = 0;
             currentItem < n;
             currentItem++) {


            /*
             * Group of the item whose prerequisites we are processing.
             */
            int currentGroup = normalizedGroup[currentItem];


            /*
             * Process every prerequisite.
             */
            for (int previousItem : beforeItems.get(currentItem)) {

                /*
                 * Group of the prerequisite item.
                 */
                int previousGroup = normalizedGroup[previousItem];


                /*
                 * -------------------------------------------------------
                 * CASE 1: BOTH ITEMS BELONG TO THE SAME GROUP
                 * -------------------------------------------------------
                 *
                 * The ordering must be enforced inside this group.
                 *
                 * Add:
                 *
                 *     previousItem -> currentItem
                 *
                 * to the item-level graph.
                 */
                if (previousGroup == currentGroup) {

                    itemGraph[previousItem].add(currentItem);

                    itemIndegree[currentItem]++;
                }


                /*
                 * -------------------------------------------------------
                 * CASE 2: ITEMS BELONG TO DIFFERENT GROUPS
                 * -------------------------------------------------------
                 *
                 * The entire prerequisite group must appear before
                 * the current item's group.
                 *
                 * Add:
                 *
                 *     previousGroup -> currentGroup
                 *
                 * to the group-level graph.
                 */
                else {

                    groupGraph[previousGroup].add(currentGroup);

                    groupIndegree[currentGroup]++;
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 6: TOPOLOGICALLY SORT THE GROUP GRAPH
         * ---------------------------------------------------------------
         *
         * This determines the order of complete group blocks.
         *
         * The helper returns:
         *
         *     Valid topological order.
         *
         *     null if a directed cycle exists.
         */
        int[] groupOrder = topologicalSort(
                totalGroups,
                groupGraph,
                groupIndegree
        );


        /*
         * A group dependency cycle means that no group ordering
         * can satisfy all cross-group dependencies.
         *
         * Return an empty list.
         */
        if (groupOrder == null) {

            return new ArrayList<>();
        }


        /*
         * ---------------------------------------------------------------
         * STEP 7: TOPOLOGICALLY SORT ITEMS INSIDE EACH GROUP
         * ---------------------------------------------------------------
         *
         * We already have the correct order of groups.
         *
         * Now we determine the correct order of items within each group.
         *
         * The item graph contains only same-group edges.
         *
         * Therefore, we can process each group independently.
         */
        List<Integer> result = new ArrayList<>(n);


        /*
         * Process groups in their topological order.
         *
         * This is important:
         *
         *     Group A must appear entirely before Group B whenever
         *     there is a dependency Group A -> Group B.
         */
        for (int groupId : groupOrder) {


            /*
             * All items belonging to the current group.
             */
            List<Integer> items = itemsByGroup[groupId];


            /*
             * Number of items in the current group.
             *
             * Used to detect an item-level cycle.
             */
            int expectedItemCount = items.size();


            /*
             * Empty groups are allowed.
             *
             * There is nothing to topologically sort.
             */
            if (expectedItemCount == 0) {
                continue;
            }


            /*
             * -----------------------------------------------------------
             * INITIALIZE THE ITEM QUEUE FOR THIS GROUP
             * -----------------------------------------------------------
             *
             * An item can enter the queue when all its SAME-GROUP
             * prerequisites have been processed.
             *
             * itemIndegree only counts same-group dependencies.
             *
             * Therefore, itemIndegree[item] == 0 means that all
             * prerequisite items inside this group are satisfied.
             */
            Queue<Integer> itemQueue = new ArrayDeque<>();


            for (int item : items) {

                if (itemIndegree[item] == 0) {

                    itemQueue.offer(item);
                }
            }


            /*
             * Number of items successfully processed in this group.
             */
            int processedItemCount = 0;


            /*
             * -----------------------------------------------------------
             * RUN KAHN'S ALGORITHM FOR THIS GROUP
             * -----------------------------------------------------------
             */
            while (!itemQueue.isEmpty()) {

                /*
                 * Remove an item whose internal prerequisites
                 * have all been processed.
                 */
                int currentItem = itemQueue.poll();


                /*
                 * Append the item to the final answer.
                 *
                 * Since we process groups in groupOrder, all items
                 * in this group will appear together.
                 *
                 * Since we process this queue topologically, all
                 * same-group dependencies will be satisfied.
                 */
                result.add(currentItem);


                /*
                 * Update the number of processed items in this group.
                 */
                processedItemCount++;


                /*
                 * Process items that depend on currentItem.
                 *
                 * Every edge in itemGraph belongs to a single group.
                 */
                for (int nextItem : itemGraph[currentItem]) {

                    /*
                     * One fewer prerequisite remains for nextItem.
                     */
                    itemIndegree[nextItem]--;


                    /*
                     * If all internal prerequisites are processed,
                     * nextItem is ready.
                     */
                    if (itemIndegree[nextItem] == 0) {

                        itemQueue.offer(nextItem);
                    }
                }
            }


            /*
             * -----------------------------------------------------------
             * STEP 8: DETECT A CYCLE INSIDE THE CURRENT GROUP
             * -----------------------------------------------------------
             *
             * If every item was processed:
             *
             *     processedItemCount == expectedItemCount
             *
             * The group is internally valid.
             *
             * Otherwise:
             *
             *     Some items still have unresolved dependencies.
             *
             *     Since the problem graph is a dependency graph,
             *     this indicates a directed cycle inside the group.
             *
             * No valid ordering exists.
             */
            if (processedItemCount != expectedItemCount) {

                return new ArrayList<>();
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 9: RETURN THE RESULT
         * ---------------------------------------------------------------
         *
         * The group topological ordering guarantees all cross-group
         * dependencies.
         *
         * Each group's item topological ordering guarantees all
         * same-group dependencies.
         *
         * Items were appended group by group, so group contiguity
         * is also guaranteed.
         */
        return result;
    }


    /*
     * =====================================================================
     * REUSABLE KAHN'S TOPOLOGICAL SORT HELPER
     * =====================================================================
     *
     * INPUT:
     *
     *     nodeCount:
     *         Number of nodes in the graph.
     *
     *     graph:
     *         Adjacency list.
     *
     *     originalIndegree:
     *         Initial indegree of every node.
     *
     * OUTPUT:
     *
     *     int[]:
     *         A valid topological ordering.
     *
     *     null:
     *         If the graph contains a directed cycle.
     *
     *
     * IMPORTANT:
     *
     * We clone the indegree array because Kahn's algorithm modifies it.
     *
     * This allows the caller to reuse the original indegree array
     * if required.
     *
     *
     * TIME COMPLEXITY:
     *
     *     O(V + E)
     *
     * SPACE COMPLEXITY:
     *
     *     O(V)
     *
     * The adjacency list is not copied.
     */
    private int[] topologicalSort(
            int nodeCount,
            List<Integer>[] graph,
            int[] originalIndegree) {


        /*
         * Kahn's algorithm decrements indegrees.
         *
         * Work on a copy so that the input array remains unchanged.
         */
        int[] indegree = originalIndegree.clone();


        /*
         * Queue contains nodes whose indegree is zero.
         */
        Queue<Integer> queue = new ArrayDeque<>();


        /*
         * Initially enqueue every node with no prerequisites.
         */
        for (int node = 0; node < nodeCount; node++) {

            if (indegree[node] == 0) {

                queue.offer(node);
            }
        }


        /*
         * Store the topological ordering.
         *
         * Every node will appear exactly once if the graph is acyclic.
         */
        int[] order = new int[nodeCount];

        int orderSize = 0;


        /*
         * Process nodes in topological order.
         */
        while (!queue.isEmpty()) {

            int currentNode = queue.poll();


            /*
             * Add the node to the topological ordering.
             */
            order[orderSize++] = currentNode;


            /*
             * Remove the outgoing dependencies of currentNode.
             *
             * Every outgoing neighbor now has one fewer prerequisite.
             */
            for (int neighbor : graph[currentNode]) {

                indegree[neighbor]--;


                /*
                 * The neighbor is ready when all prerequisites
                 * have been processed.
                 */
                if (indegree[neighbor] == 0) {

                    queue.offer(neighbor);
                }
            }
        }


        /*
         * If we processed fewer nodes than expected, the graph
         * contains a directed cycle.
         */
        if (orderSize != nodeCount) {

            return null;
        }


        return order;
    }


    /*
     * =====================================================================
     * APPROACH 2: GLOBAL ITEM TOPOLOGICAL SORT + GROUP BUCKETING
     * =====================================================================
     *
     * ALTERNATIVE OPTIMAL SOLUTION
     *
     * This version differs only in how we order the individual items.
     *
     * Instead of topologically sorting items separately inside each group,
     * we topologically sort the entire item graph globally.
     *
     * This works because itemGraph contains ONLY same-group dependencies.
     *
     * After obtaining a global item order:
     *
     *     1. Put each item into its group bucket.
     *
     *     2. Preserve the relative order in which items appear in
     *        the global item topological ordering.
     *
     *     3. Append group buckets in group topological order.
     *
     *
     * Why does this work?
     *
     * A global topological ordering respects every edge in itemGraph.
     *
     * Restricting that ordering to one group preserves the relative
     * order of all items in that group.
     *
     * Therefore, every group's internal dependencies remain valid.
     *
     *
     * Time Complexity:
     *
     *     O(n + totalGroups + E)
     *
     * Space Complexity:
     *
     *     O(n + totalGroups + E)
     */
    public List<Integer> sortItemsUsingGlobalItemTopologicalSort(
            int n,
            int m,
            int[] group,
            List<List<Integer>> beforeItems) {


        /*
         * ---------------------------------------------------------------
         * STEP 1: NORMALIZE UNGROUPED ITEMS
         * ---------------------------------------------------------------
         */
        int[] normalizedGroup = group.clone();

        int totalGroups = m;


        for (int item = 0; item < n; item++) {

            if (normalizedGroup[item] == -1) {

                normalizedGroup[item] = totalGroups++;

            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE BOTH GRAPHS
         * ---------------------------------------------------------------
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] groupGraph = new ArrayList[totalGroups];

        @SuppressWarnings("unchecked")
        List<Integer>[] itemGraph = new ArrayList[n];


        for (int groupId = 0;
             groupId < totalGroups;
             groupId++) {

            groupGraph[groupId] = new ArrayList<>();
        }


        for (int item = 0; item < n; item++) {

            itemGraph[item] = new ArrayList<>();
        }


        /*
         * Indegree arrays for both graphs.
         */
        int[] groupIndegree = new int[totalGroups];

        int[] itemIndegree = new int[n];


        /*
         * ---------------------------------------------------------------
         * STEP 3: BUILD BOTH DEPENDENCY GRAPHS
         * ---------------------------------------------------------------
         */
        for (int currentItem = 0;
             currentItem < n;
             currentItem++) {

            int currentGroup = normalizedGroup[currentItem];


            for (int previousItem : beforeItems.get(currentItem)) {

                int previousGroup = normalizedGroup[previousItem];


                /*
                 * Same group:
                 *
                 * Maintain item-level dependency.
                 */
                if (previousGroup == currentGroup) {

                    itemGraph[previousItem].add(currentItem);

                    itemIndegree[currentItem]++;
                }


                /*
                 * Different groups:
                 *
                 * Maintain group-level dependency.
                 */
                else {

                    groupGraph[previousGroup].add(currentGroup);

                    groupIndegree[currentGroup]++;
                }
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 4: TOPOLOGICALLY SORT GROUPS
         * ---------------------------------------------------------------
         */
        int[] groupOrder = topologicalSort(
                totalGroups,
                groupGraph,
                groupIndegree
        );


        /*
         * A cycle between groups makes the ordering impossible.
         */
        if (groupOrder == null) {

            return new ArrayList<>();
        }


        /*
         * ---------------------------------------------------------------
         * STEP 5: TOPOLOGICALLY SORT ALL ITEMS
         * ---------------------------------------------------------------
         *
         * itemGraph contains only same-group dependencies.
         *
         * Therefore, any topological ordering of this entire graph
         * is valid for every group independently.
         */
        int[] itemOrder = topologicalSort(
                n,
                itemGraph,
                itemIndegree
        );


        /*
         * If fewer than n items can be processed:
         *
         * A cycle exists inside at least one group.
         */
        if (itemOrder == null) {

            return new ArrayList<>();
        }


        /*
         * ---------------------------------------------------------------
         * STEP 6: CREATE GROUP BUCKETS
         * ---------------------------------------------------------------
         *
         * The global item ordering may interleave items from different
         * groups.
         *
         * We collect them into separate group buckets.
         *
         * IMPORTANT:
         *
         * We traverse itemOrder from beginning to end.
         *
         * Therefore, relative ordering inside each group is preserved.
         */
        @SuppressWarnings("unchecked")
        List<Integer>[] itemsByGroup = new ArrayList[totalGroups];


        for (int groupId = 0;
             groupId < totalGroups;
             groupId++) {

            itemsByGroup[groupId] = new ArrayList<>();
        }


        /*
         * Bucket each item according to its normalized group.
         */
        for (int item : itemOrder) {

            int groupId = normalizedGroup[item];

            itemsByGroup[groupId].add(item);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 7: CONCATENATE GROUPS IN TOPOLOGICAL ORDER
         * ---------------------------------------------------------------
         *
         * This guarantees group contiguity.
         */
        List<Integer> result = new ArrayList<>(n);


        for (int groupId : groupOrder) {

            result.addAll(itemsByGroup[groupId]);
        }


        return result;
    }


    /*
     * =====================================================================
     * APPROACH COMPARISON
     * =====================================================================
     *
     * APPROACH 1:
     *
     *     Two-level Kahn's algorithm:
     *
     *         1. Topologically sort the group graph.
     *
     *         2. Topologically sort each group's item graph.
     *
     *         3. Append group results.
     *
     *     Time:
     *
     *         O(n + totalGroups + E)
     *
     *     Space:
     *
     *         O(n + totalGroups + E)
     *
     *
     * APPROACH 2:
     *
     *     Global item topological sort + group bucketing:
     *
     *         1. Topologically sort the group graph.
     *
     *         2. Topologically sort all items using only same-group edges.
     *
     *         3. Bucket items by group while preserving item order.
     *
     *         4. Append buckets in group order.
     *
     *     Time:
     *
     *         O(n + totalGroups + E)
     *
     *     Space:
     *
     *         O(n + totalGroups + E)
     *
     *
     * Both approaches are correct and have the same asymptotic complexity.
     *
     * I prefer Approach 1 when explaining the problem because it directly
     * expresses the two-level dependency structure.
     *
     * Approach 2 is a useful simplification when implementing the solution.
     *
     *
     * =====================================================================
     * WHAT TO SAY IN AN INTERVIEW
     * =====================================================================
     *
     * "A normal topological sort is insufficient because it can satisfy
     *  all item dependencies while interleaving items from the same group.
     *
     *  I will treat every group as a block.
     *
     *  First, I assign a unique group to every ungrouped item.
     *
     *  Then, for each dependency u -> v:
     *
     *      If u and v belong to the same group, I add an item-level edge.
     *
     *      Otherwise, I add a group-level edge from group[u] to group[v].
     *
     *  I topologically sort the group graph to determine the order
     *  of group blocks.
     *
     *  I also topologically sort the item dependencies to determine
     *  a valid order inside each group.
     *
     *  If either graph contains a cycle, no solution exists.
     *
     *  Otherwise, I append all items of each group together according
     *  to the group topological order.
     *
     *  This satisfies both dependency ordering and group contiguity.
     *
     *  The overall time and space complexity are O(n + m + E)."
     */
}
