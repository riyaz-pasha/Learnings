/**
 * Definition for singly-linked list.
 */
class ListNode {
    int val;
    ListNode next;

    ListNode(int val) {
        this.val = val;
        this.next = null;
    }
}

public class RemoveNodesPattern {

    /**
     * Removes nodes in pattern:
     * Keep m nodes, delete next n nodes, repeat.
     */
    public static ListNode deleteNodes(ListNode head, int m, int n) {

        // Edge case
        if (head == null) return null;

        ListNode current = head;

        while (current != null) {

            // 🔹 Step 1: Skip m-1 nodes (stay at m-th node)
            for (int i = 1; i < m && current != null; i++) {
                current = current.next;
            }

            // If we reached end, break
            if (current == null) break;

            // 🔹 Step 2: Delete next n nodes
            ListNode temp = current.next;

            for (int i = 0; i < n && temp != null; i++) {
                temp = temp.next;
            }

            // 🔹 Step 3: Connect m-th node to (m+n+1)-th node
            current.next = temp;

            // 🔹 Step 4: Move current to next valid node
            current = temp;
        }

        return head;
    }

    public static ListNode deleteNodesRecursive(ListNode head, int m, int n) {
        if (head == null) return null;

        ListNode current = head;

        // Skip m-1 nodes
        for (int i = 1; i < m && current != null; i++) {
            current = current.next;
        }

        if (current == null) return head;

        // Delete next n nodes
        ListNode temp = current.next;
        for (int i = 0; i < n && temp != null; i++) {
            temp = temp.next;
        }

        // Recursive call for rest
        current.next = deleteNodesRecursive(temp, m, n);

        return head;
    }

}



















































/*
 * LeetCode 1474: Delete N Nodes After M Nodes of a Linked List
 *
 * Given the head of a linked list and two integers m and n:
 * 1. Keep the first m nodes.
 * 2. Delete the next n nodes.
 * 3. Repeat until the end of the list.
 *
 * Example 1:
 * Input:  head = [1,2,3,4,5,6,7,8,9,10,11,12,13], m = 2, n = 3
 * Output: [1,2,6,7,11,12]
 *
 * Example 2:
 * Input:  head = [1,2,3,4,5,6,7,8,9,10,11], m = 1, n = 3
 * Output: [1,5,9]
 *
 * Example 3:
 * Input:  head = [1,2,3,4,5,6,7,8,9,10,11], m = 3, n = 1
 * Output: [1,2,3,5,6,7,9,10,11]
 *
 * Constraints:
 * 1 <= number of nodes <= 10^4
 * 1 <= m, n <= 1000
 *
 * Node Definition:
 * public class ListNode {
 *     int val;
 *     ListNode next;
 *     ListNode() {}
 *     ListNode(int val) { this.val = val; }
 *     ListNode(int val, ListNode next) {
 *         this.val = val;
 *         this.next = next;
 *     }
 * }
 */

public class DeleteNNodesAfterMNodes {

    /*
     * APPROACH 1: Iterative Two-Pointer (OPTIMAL)
     *
     * Idea:
     * Maintain two pointers:
     *
     * 1. current: Traverses the original list.
     * 2. lastKept: Points to the last node that must remain.
     *
     * For every group:
     * Step 1: Move current across m nodes, keeping them.
     *         Update lastKept to the last node in this group.
     *
     * Step 2: Move current across the next n nodes.
     *         These nodes are skipped/deleted.
     *
     * Step 3: Connect lastKept.next to current.
     *         This bypasses all deleted nodes.
     *
     * Step 4: Repeat from current.
     *
     * Example:
     * Input:  1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 9
     *         m = 2, n = 3
     *
     * Keep:   1 -> 2
     * Delete:          3 -> 4 -> 5
     * Keep:                       6 -> 7
     * Delete:                              8 -> 9
     *
     * Result: 1 -> 2 -> 6 -> 7
     *
     * Important:
     * We do NOT need a dummy node because the first m nodes
     * are always retained. Therefore, the original head
     * never changes.
     *
     * Time Complexity: O(L)
     * - Let L be the original number of nodes.
     * - Each iteration processes at most m kept nodes and
     *   n deleted nodes.
     * - Although there are two inner loops, they do not
     *   repeatedly traverse the same nodes.
     * - Every node is visited exactly once:
     *   either in the keep phase or in the delete phase.
     * - Total pointer movements <= L.
     * - Therefore, time complexity is O(L).
     *
     * Space Complexity: O(1)
     * - Only current and lastKept references are maintained.
     * - No new nodes, arrays, collections, or recursion are used.
     * - Existing next pointers are modified in-place.
     * - Auxiliary space remains constant regardless of L.
     */
    public ListNode deleteNodes(ListNode head, int m, int n) {

        ListNode current = head;

        while (current != null) {

            ListNode lastKept = null;

            // PHASE 1: Keep the next m nodes.
            // current moves to the node immediately after these m nodes.
            for (int i = 0; i < m && current != null; i++) {

                lastKept = current;
                current = current.next;
            }

            // If the list ended while keeping nodes,
            // there are no more nodes to delete.
            if (current == null) {
                break;
            }

            // PHASE 2: Skip/delete the next n nodes.
            for (int i = 0; i < n && current != null; i++) {
                current = current.next;
            }

            // PHASE 3: Connect the last kept node to the
            // first node after the deleted segment.
            lastKept.next = current;
        }

        return head;
    }

    /*
     * APPROACH 2: Iterative Single-Pointer (Using Last Kept Node)
     *
     * Idea:
     * Instead of using separate keep and delete phases with
     * two pointers, use a pointer that always identifies
     * the last node retained in the result.
     *
     * For every group:
     * 1. Move lastKept forward m - 1 times.
     *    It now points to the m-th node.
     * 2. Start deleting from lastKept.next.
     * 3. Move the deletion pointer n times.
     * 4. Connect lastKept.next to the remaining node.
     * 5. Continue from the remaining node.
     *
     * Example:
     * Input:  1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7
     *         m = 2, n = 2
     *
     * lastKept = 2
     * Delete: 3 -> 4
     * Connect: 2.next = 5
     *
     * Next group:
     * lastKept = 6
     * Delete: 7
     *
     * Result: 1 -> 2 -> 5 -> 6
     *
     * Time Complexity: O(L)
     * - Each node is traversed at most once.
     * - The keep traversal accounts for retained nodes.
     * - The delete traversal accounts for skipped nodes.
     * - Total pointer movements are bounded by L.
     *
     * Space Complexity: O(1)
     * - Uses only a constant number of node references.
     * - No additional data structures are created.
     */
    public ListNode deleteNodesSinglePointer(ListNode head, int m, int n) {

        ListNode lastKept = head;

        while (lastKept != null) {

            // Move to the m-th node of the current group.
            for (int i = 1; i < m && lastKept != null; i++) {
                lastKept = lastKept.next;
            }

            // Fewer than m nodes remain.
            // All remaining nodes must be kept.
            if (lastKept == null) {
                break;
            }

            // Start from the first node to be deleted.
            ListNode current = lastKept.next;

            // Skip the next n nodes.
            for (int i = 0; i < n && current != null; i++) {
                current = current.next;
            }

            // Remove skipped nodes by reconnecting pointers.
            lastKept.next = current;

            // Continue from the first node after the deleted segment.
            // If current is null, the loop terminates.
            lastKept = current;
        }

        return head;
    }

    /*
     * APPROACH 3: Iterative Using Explicit Keep/Delete Counters
     *
     * Idea:
     * Explicitly maintain two counters:
     *
     * keepCount = number of nodes still to keep.
     * deleteCount = number of nodes still to delete.
     *
     * Maintain:
     * 1. current: Current node being processed.
     * 2. previous: Last node retained in the result.
     *
     * If keepCount > 0:
     * - Keep current.
     * - Move previous and current forward.
     * - Decrement keepCount.
     *
     * Otherwise:
     * - Skip current.
     * - Connect previous.next to current.next.
     * - Decrement deleteCount.
     *
     * Once deleteCount becomes zero, reset both counters.
     *
     * This approach directly models the problem statement.
     *
     * Time Complexity: O(L)
     * - Every original node is processed once.
     * - Each processing step performs constant-time operations.
     * - Total work is O(L).
     *
     * Space Complexity: O(1)
     * - Uses two pointers and two integer counters.
     * - No additional memory proportional to input size.
     */
    public ListNode deleteNodesWithCounters(ListNode head, int m, int n) {

        ListNode current = head;
        ListNode previous = null;

        int keepCount = m;
        int deleteCount = 0;

        while (current != null) {

            if (keepCount > 0) {

                // Keep current node.
                previous = current;
                current = current.next;
                keepCount--;

            } else {

                // Delete current node.
                // previous is guaranteed to exist because m >= 1.
                previous.next = current.next;
                current = current.next;
                deleteCount++;

                // Finished deleting n nodes.
                // Start a new keep/delete cycle.
                if (deleteCount == n) {
                    keepCount = m;
                    deleteCount = 0;
                }
            }
        }

        return head;
    }

    /*
     * APPROACH 4: Recursive Solution
     *
     * Idea:
     * Process one complete keep/delete group.
     * Then recursively process the remaining list.
     *
     * Steps:
     * 1. Traverse and retain m nodes.
     * 2. Traverse and skip n nodes.
     * 3. Connect the last retained node to the remaining list.
     * 4. Recursively process the remaining list.
     *
     * Example:
     * Input: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7
     *        m = 2, n = 2
     *
     * First recursive call:
     * Keep 1, 2
     * Skip 3, 4
     * Connect 2.next to 5
     *
     * Second recursive call:
     * Keep 5, 6
     * Skip 7
     *
     * Result: 1 -> 2 -> 5 -> 6
     *
     * Time Complexity: O(L)
     * - Every node is traversed at most once across all calls.
     * - Each node belongs to exactly one keep or delete segment.
     * - Total traversal work is O(L).
     *
     * Space Complexity: O(L / (m + n)) recursive stack frames
     * - Each recursive call processes one keep/delete group.
     * - A full group consumes at most m + n nodes.
     * - Therefore, the number of recursive calls is approximately
     *   ceil(L / (m + n)).
     * - Each call requires one stack frame.
     * - Since m and n are at least 1, worst-case stack usage
     *   is O(L), for example when m = n = 1.
     *
     * Note:
     * Recursive solutions can cause StackOverflowError for
     * sufficiently large linked lists.
     */
    public ListNode deleteNodesRecursive(ListNode head, int m, int n) {

        // Base case: no nodes remain.
        if (head == null) {
            return null;
        }

        ListNode lastKept = head;

        // PHASE 1: Keep m nodes.
        for (int i = 1; i < m && lastKept.next != null; i++) {
            lastKept = lastKept.next;
        }

        // If fewer than m nodes remain, keep all of them.
        if (lastKept.next == null) {
            return head;
        }

        // PHASE 2: Skip the next n nodes.
        ListNode current = lastKept.next;

        for (int i = 0; i < n && current != null; i++) {
            current = current.next;
        }

        // PHASE 3: Connect the retained group to the remaining list.
        lastKept.next = deleteNodesRecursive(current, m, n);

        return head;
    }

    /*
     * APPROACH 5: Build a New Linked List
     *
     * Idea:
     * Instead of modifying the original list, construct a new list.
     *
     * Maintain:
     * 1. current: Traverses the original list.
     * 2. dummy: Dummy node for the result.
     * 3. tail: Last node in the result.
     *
     * For every group:
     * - Copy m nodes into the result.
     * - Skip the next n nodes.
     * - Repeat.
     *
     * This approach demonstrates the alternative of constructing
     * a result instead of modifying existing links.
     *
     * Time Complexity: O(L)
     * - Every original node is visited at most once.
     * - Every retained node is copied in O(1) time.
     * - Total traversal and copying work is O(L).
     *
     * Space Complexity: O(K), where K is the number of retained nodes.
     * - A new node is allocated for every retained node.
     * - In the worst case, all L nodes are retained.
     * - Therefore, worst-case auxiliary space is O(L).
     *
     * Note:
     * This approach does not satisfy the in-place modification
     * follow-up because it allocates replacement nodes.
     */
    public ListNode deleteNodesNewList(ListNode head, int m, int n) {

        ListNode dummy = new ListNode(-1);
        ListNode tail = dummy;

        ListNode current = head;

        while (current != null) {

            // Copy the next m nodes.
            for (int i = 0; i < m && current != null; i++) {

                tail.next = new ListNode(current.val);
                tail = tail.next;

                current = current.next;
            }

            // Skip the next n nodes.
            for (int i = 0; i < n && current != null; i++) {
                current = current.next;
            }
        }

        return dummy.next;
    }

    /*
     * APPROACH COMPARISON
     *
     * +--------------------------------+----------+----------------+
     * | Approach                       | Time     | Auxiliary Space|
     * +--------------------------------+----------+----------------+
     * | Two-Pointer Iterative          | O(L)     | O(1)           |
     * | Single-Pointer Iterative       | O(L)     | O(1)           |
     * | Explicit Keep/Delete Counters  | O(L)     | O(1)           |
     * | Recursive                      | O(L)     | O(L/(m+n))     |
     * | New Linked List                | O(L)     | O(L)           |
     * +--------------------------------+----------+----------------+
     *
     * L = Original linked list length.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Prefer APPROACH 1: Two-Pointer Iterative.
     *
     * It clearly separates the three operations:
     * 1. Keep m nodes.
     * 2. Skip n nodes.
     * 3. Reconnect the pointers.
     *
     * IMPORTANT POINTER INSIGHT:
     *
     * lastKept.next = current;
     *
     * This single assignment removes the entire skipped segment
     * from the reachable linked list.
     *
     * We do not need to individually delete nodes or shift elements.
     * We simply bypass them by changing the next pointer.
     *
     * EDGE CASES:
     *
     * 1. Fewer than m nodes remain:
     *    Keep all remaining nodes.
     *
     * 2. Exactly m nodes remain:
     *    Keep all remaining nodes; nothing to delete.
     *
     * 3. Fewer than n nodes remain after keeping m:
     *    Delete all remaining nodes.
     *
     * 4. Exactly n nodes remain after keeping m:
     *    Delete all remaining nodes.
     *
     * 5. m = 1, n = 1:
     *    Keep one node, delete one node, repeat.
     *
     * 6. m > list length:
     *    Keep the entire list.
     *
     * 7. n > remaining nodes:
     *    Delete all remaining nodes.
     */
}
