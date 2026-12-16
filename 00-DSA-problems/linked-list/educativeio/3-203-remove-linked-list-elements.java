class Solution {

    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    public ListNode removeElements(ListNode head, int k) {
        ListNode dummy = new ListNode(0); // new list
        ListNode tail = dummy;

        while (head != null) {
            if (head.val != k) {
                tail.next = new ListNode(head.val); // create new node
                tail = tail.next;
            }
            head = head.next;
        }

        return dummy.next;
    }
}

class Solution2 {

    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    public ListNode removeElements(ListNode head, int k) {

        // Dummy node helps handle edge cases like deleting head
        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode prev = dummy;

        while (prev.next != null) {

            if (prev.next.val == k) {
                // Skip the node
                prev.next = prev.next.next;
            } else {
                // Move forward only when no deletion
                prev = prev.next;
            }
        }

        return dummy.next;
    }
}

class Solution3 {

    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    public ListNode removeElements(ListNode head, int k) {
        if (head == null) return null;

        // Process rest of list first
        head.next = removeElements(head.next, k);

        // Decide whether to keep current node
        if (head.val == k) {
            return head.next; // skip current
        }

        return head;
    }
}


























































/*
 * LeetCode 203: Remove Linked List Elements
 *
 * Given the head of a linked list and an integer val, remove all nodes
 * whose value equals val and return the updated head.
 *
 * Example:
 * Input:  1 -> 2 -> 6 -> 3 -> 4 -> 5 -> 6, val = 6
 * Output: 1 -> 2 -> 3 -> 4 -> 5
 *
 * Edge Cases:
 * 1. Empty linked list.
 * 2. All nodes contain val.
 * 3. Head node contains val.
 * 4. Multiple consecutive nodes contain val.
 * 5. No node contains val.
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

public class RemoveLinkedListElements {

    /*
     * APPROACH 1: Dummy Node + Iterative Traversal (OPTIMAL)
     *
     * Idea:
     * Create a dummy node pointing to head.
     * Maintain a previous pointer that always points to the last
     * node that should remain in the resulting list.
     *
     * For every next node:
     * 1. If its value equals val, skip it.
     * 2. Otherwise, move previous forward.
     *
     * Why use a dummy node?
     * The original head itself might need to be removed.
     * Dummy node provides a common predecessor for every node,
     * including the original head.
     *
     * Example:
     * Dummy -> 6 -> 6 -> 1 -> 2 -> 6 -> 3
     *          ^
     *         prev
     *
     * Remove 6:
     * Dummy -> 1 -> 2 -> 3
     *
     * Time Complexity: O(n)
     * - We visit each of the n nodes exactly once.
     * - Each node requires only a constant-time comparison
     *   and pointer update.
     * - Therefore, total work is proportional to n.
     *
     * Space Complexity: O(1)
     * - Only dummy and prev references are used.
     * - No additional nodes are created except one dummy node.
     * - The number of extra references remains constant,
     *   regardless of the input size.
     */
    public ListNode removeElements(ListNode head, int val) {

        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        ListNode prev = dummy;

        while (prev.next != null) {

            if (prev.next.val == val) {

                // Remove the next node by bypassing it.
                // Do not move prev because the new next node
                // might also contain val.
                prev.next = prev.next.next;

            } else {

                // Current node is valid, so move forward.
                prev = prev.next;
            }
        }

        // dummy.next represents the potentially updated head.
        return dummy.next;
    }

    /*
     * APPROACH 2: Iterative Traversal Without Dummy Node
     *
     * Idea:
     * First remove all matching nodes from the beginning of the list.
     * Then traverse the remaining list and remove matching nodes
     * using a previous pointer.
     *
     * Why separate head processing?
     * The head has no previous node, so it cannot be removed
     * using the usual previous.next pointer manipulation.
     *
     * Example:
     * Input:  6 -> 6 -> 1 -> 2 -> 6 -> 3
     *
     * Step 1: Remove matching head nodes.
     *         1 -> 2 -> 6 -> 3
     *
     * Step 2: Remove matching nodes after the head.
     *         1 -> 2 -> 3
     *
     * Time Complexity: O(n)
     * - The initial loop processes consecutive matching head nodes.
     * - The second loop processes all remaining nodes.
     * - No node is visited more than once.
     * - Total traversal is bounded by n operations.
     *
     * Space Complexity: O(1)
     * - Uses only head and prev references.
     * - No additional data structures or nodes are required.
     */
    public ListNode removeElementsWithoutDummy(ListNode head, int val) {

        // Remove all matching nodes from the beginning.
        while (head != null && head.val == val) {
            head = head.next;
        }

        // If every node was removed, the list is empty.
        if (head == null) {
            return null;
        }

        ListNode prev = head;

        while (prev.next != null) {

            if (prev.next.val == val) {

                // Remove the next node.
                // Keep prev unchanged to handle consecutive matches.
                prev.next = prev.next.next;

            } else {

                // Move forward only when the next node is valid.
                prev = prev.next;
            }
        }

        return head;
    }

    /*
     * APPROACH 3: Recursive Solution
     *
     * Idea:
     * Recursively process the remaining list first.
     * Then decide whether to keep or remove the current node.
     *
     * Recurrence:
     *
     * remove(head):
     *
     * 1. Base case:
     *    If head == null, return null.
     *
     * 2. Recursively process:
     *    head.next = remove(head.next)
     *
     * 3. Decide:
     *    If head.val == val, return head.next.
     *    Otherwise, return head.
     *
     * Example:
     * Input: 1 -> 6 -> 2 -> 6 -> 3
     *
     * Recursive calls move forward:
     * 1 -> 6 -> 2 -> 6 -> 3 -> null
     *
     * Processing happens backward:
     * 3  -> keep
     * 6  -> remove
     * 2  -> keep
     * 6  -> remove
     * 1  -> keep
     *
     * Output: 1 -> 2 -> 3
     *
     * Time Complexity: O(n)
     * - Every node generates exactly one recursive call.
     * - Each call performs constant-time pointer operations.
     * - Therefore, total work is O(n).
     *
     * Space Complexity: O(n)
     * - Each recursive call occupies a stack frame.
     * - For n nodes, there can be n recursive calls before
     *   reaching the null base case.
     * - The maximum recursion stack depth is n.
     * - Unlike iterative solutions, this requires O(n) auxiliary
     *   stack space.
     *
     * Important:
     * For a very long linked list, recursion can cause
     * StackOverflowError in Java.
     */
    public ListNode removeElementsRecursive(ListNode head, int val) {

        // Base case: end of linked list.
        if (head == null) {
            return null;
        }

        // Recursively process the remaining nodes.
        head.next = removeElementsRecursive(head.next, val);

        // Remove current node if its value matches.
        if (head.val == val) {
            return head.next;
        }

        // Keep current node.
        return head;
    }

    /*
     * APPROACH 4: Iterative Solution Using a New Linked List
     *
     * Idea:
     * Build a completely new linked list containing only nodes
     * whose values do not equal val.
     *
     * Maintain:
     * 1. newDummy: Dummy node for the resulting list.
     * 2. tail: Last node of the resulting list.
     *
     * Traverse the original list:
     * - Skip nodes containing val.
     * - Create a new node for every valid node.
     * - Append it to the resulting list.
     *
     * Example:
     * Original: 1 -> 6 -> 2 -> 3
     *
     * New list:
     * Dummy -> 1 -> 2 -> 3
     *
     * Return: newDummy.next
     *
     * Time Complexity: O(n)
     * - Every original node is visited exactly once.
     * - Creating and attaching a new node takes O(1).
     * - Total work is O(n).
     *
     * Space Complexity: O(n)
     * - In the worst case, no node needs removal.
     * - We create n new nodes.
     * - Therefore, auxiliary space is O(n).
     *
     * Important:
     * This approach creates a separate list.
     * It does not modify or reuse the original nodes.
     */
    public ListNode removeElementsNewList(ListNode head, int val) {

        ListNode dummy = new ListNode(-1);
        ListNode tail = dummy;

        ListNode current = head;

        while (current != null) {

            if (current.val != val) {

                // Create a new node instead of reusing the original.
                ListNode newNode = new ListNode(current.val);

                // Append the new node to the result list.
                tail.next = newNode;
                tail = newNode;
            }

            current = current.next;
        }

        return dummy.next;
    }

    /*
     * APPROACH 5: Recursive Solution Using a Helper Method
     *
     * This is logically equivalent to Approach 3.
     * The difference is that we explicitly use a helper method
     * to separate the public API from recursive processing.
     *
     * Useful when the public method needs additional preprocessing
     * or when the recursive logic is reused elsewhere.
     *
     * Time Complexity: O(n)
     * - Exactly one recursive call per node.
     * - Constant work per node.
     *
     * Space Complexity: O(n)
     * - Maximum recursive call stack depth is n.
     */
    public ListNode removeElementsRecursiveHelper(ListNode head, int val) {
        return removeHelper(head, val);
    }

    private ListNode removeHelper(ListNode node, int val) {

        if (node == null) {
            return null;
        }

        node.next = removeHelper(node.next, val);

        return node.val == val ? node.next : node;
    }

    /*
     * APPROACH COMPARISON
     *
     * +-----------------------------+----------+----------+
     * | Approach                    | Time     | Space    |
     * +-----------------------------+----------+----------+
     * | Dummy Node + Iterative      | O(n)     | O(1)     |
     * | Without Dummy + Iterative   | O(n)     | O(1)     |
     * | Recursive                   | O(n)     | O(n)     |
     * | New Linked List             | O(n)     | O(n)     |
     * | Recursive Helper            | O(n)     | O(n)     |
     * +-----------------------------+----------+----------+
     *
     * RECOMMENDATION:
     *
     * Use Approach 1 (Dummy Node + Iterative).
     *
     * Reasons:
     * 1. Handles head deletion naturally.
     * 2. Handles consecutive matching nodes.
     * 3. Requires O(1) auxiliary space.
     * 4. Modifies the original linked list without creating
     *    replacement nodes.
     * 5. Simple pointer manipulation.
     *
     * INTERVIEW TIP:
     *
     * Whenever a linked list problem involves deleting nodes,
     * inserting nodes, or modifying the head, consider using
     * a dummy node.
     *
     * It eliminates special handling for the head and allows
     * uniform pointer manipulation throughout the list.
     */
}
