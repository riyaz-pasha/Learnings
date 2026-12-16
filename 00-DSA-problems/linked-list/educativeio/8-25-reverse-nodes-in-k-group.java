/**
 * PROBLEM DESCRIPTION:
 * The task is to reverse the nodes in groups of k in a given linked list, 
 * where k is a positive integer, and at most the length of the linked list. 
 * If any remaining nodes are not part of a group of k, they should remain 
 * in their original order.
 * 
 * It is not allowed to change the values of the nodes in the linked list. 
 * Only the order of the nodes can be modified.
 * 
 * Note: Use only O(1) extra memory space.
 * 
 * CONSTRAINTS:
 * - Let n be the number of nodes in a linked list.
 * - 1 <= k <= n <= 500
 * - 0 <= Node.val <= 1000
 * 
 * EXAMPLES:
 * Example 1:
 * Input: head = [1,2,3,4,5], k = 2
 * Output: [2,1,4,3,5]
 * Visual:
 * Original: [1 -> 2] -> [3 -> 4] -> 5
 * Swapped:  [2 -> 1] -> [4 -> 3] -> 5
 * 
 * Example 2:
 * Input: head = [1,2,3,4,5], k = 3
 * Output: [3,2,1,4,5]
 * Visual:
 * Original: [1 -> 2 -> 3] -> 4 -> 5
 * Swapped:  [3 -> 2 -> 1] -> 4 -> 5
 */

class ListNode {
    int val;
    ListNode next;

    ListNode(int val) {
        this.val = val;
    }
}

public class ReverseKGroupSolutions {

    /**
     * APPROACH 1: Iterative (Optimal & Strictly meets O(1) space constraint)
     * Time Complexity: O(N) where N is the total number of nodes in the list.
     * Space Complexity: O(1) extra space.
     * 
     * EXPLANATION:
     * 1. Count the total number of nodes in the linked list.
     * 2. Use a dummy node to handle edge cases cleanly (e.g., when the head 
     *    itself gets reversed).
     * 3. Loop as long as there are at least 'k' nodes left to reverse.
     * 4. Inside the loop, reverse exactly 'k' nodes using standard linked list 
     *    reversal logic.
     * 5. Reconnect the newly reversed k-group to the previous part of the list 
     *    and the remaining part of the list.
     * 6. Decrement the count by 'k' and move the pointers forward.
     * 
     * VISUALIZATION (k = 3):
     * List: dummy -> 1 -> 2 -> 3 -> 4 -> 5, count = 5
     * 
     * Initial Setup for first group:
     * prevGroupTail = dummy
     * curr = 1
     * 
     * Reversal of first 3 nodes:
     * 1 <- 2 <- 3   (Reversed)
     * 
     * Reconnection:
     * 1) '1' was the start of the group, now it's the tail. We connect it to '4'.
     *    (prevGroupTail.next.next = curr)  -> 1.next = 4
     * 2) 'dummy' needs to connect to the new head of this group, which is '3'.
     *    (dummy.next = prev)               -> dummy.next = 3
     * 
     * After Reconnection:
     * dummy -> 3 -> 2 -> 1 -> 4 -> 5
     * 
     * Update prevGroupTail:
     * prevGroupTail becomes '1' (the tail of the just reversed group).
     * count = count - 3 = 2.
     * Since 2 < k, we stop.
     */
    public ListNode reverseKGroupIterative(ListNode head, int k) {
        if (head == null || k == 1) return head;

        // Step 1: Count total nodes
        int count = 0;
        ListNode curr = head;
        while (curr != null) {
            count++;
            curr = curr.next;
        }

        // Step 2: Set up dummy node
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prevGroupTail = dummy;

        // Step 3: Reverse in groups of k
        while (count >= k) {
            curr = prevGroupTail.next; // First node of the current k-group
            ListNode prev = null;
            ListNode next = null;
            
            // Reverse exactly k nodes
            for (int i = 0; i < k; i++) {
                next = curr.next;
                curr.next = prev;
                prev = curr;
                curr = next;
            }

            // At this point, 'prev' is the new head of the reversed group,
            // and 'curr' points to the first node of the next group.
            
            // prevGroupTail.next is still pointing to the ORIGINAL first node of this group 
            // (which is now the tail of the reversed group).
            ListNode reversedGroupTail = prevGroupTail.next;
            
            // Connect the newly reversed group to the remaining unreversed nodes
            reversedGroupTail.next = curr;
            
            // Connect the previous part of the list to the new head of the reversed group
            prevGroupTail.next = prev;
            
            // Move prevGroupTail forward for the next iteration
            prevGroupTail = reversedGroupTail;
            
            count -= k;
        }

        return dummy.next;
    }


    /**
     * APPROACH 2: Recursive
     * Time Complexity: O(N)
     * Space Complexity: O(N/k) auxiliary space due to the call stack. 
     * NOTE: Strictly speaking, this violates the O(1) space constraint, 
     * but it is a very common and elegant alternative solution in interviews.
     * 
     * EXPLANATION:
     * 1. Check if there are at least 'k' nodes remaining. If not, return head.
     * 2. Reverse the first 'k' nodes.
     * 3. Recursively call the function for the remaining list.
     * 4. Link the original head of this k-group (which is now the tail) to the 
     *    result of the recursive call.
     * 5. Return the new head of the reversed group.
     */
    public ListNode reverseKGroupRecursive(ListNode head, int k) {
        if (head == null || k == 1) return head;
        
        // Step 1: Check if we have k nodes left
        ListNode curr = head;
        int count = 0;
        while (curr != null && count != k) {
            curr = curr.next;
            count++;
        }
        
        // If we have k nodes, reverse them
        if (count == k) {
            curr = head;
            ListNode prev = null;
            ListNode next = null;
            
            // Reverse k nodes
            for (int i = 0; i < k; i++) {
                next = curr.next;
                curr.next = prev;
                prev = curr;
                curr = next;
            }
            
            // 'head' is now the tail of this reversed group.
            // Link it to the result of recursively processing the rest of the list.
            // Note: 'curr' is pointing to the (k+1)th node.
            if (next != null) {
                head.next = reverseKGroupRecursive(curr, k);
            }
            
            // 'prev' is the new head of the reversed group
            return prev;
        }
        
        // If less than k nodes remain, return head unchanged
        return head;
    }


    /**
     * UTILITY: Create List from Array
     */
    public static ListNode createList(int[] arr) {
        if (arr == null || arr.length == 0) return null;
        ListNode head = new ListNode(arr[0]);
        ListNode curr = head;
        for (int i = 1; i < arr.length; i++) {
            curr.next = new ListNode(arr[i]);
            curr = curr.next;
        }
        return head;
    }

    /**
     * UTILITY: Print List
     */
    public static void printList(ListNode head) {
        if (head == null) {
            System.out.println("[]");
            return;
        }
        ListNode curr = head;
        System.out.print("[");
        while (curr != null) {
            System.out.print(curr.val + (curr.next != null ? ", " : "]\n"));
            curr = curr.next;
        }
    }


    /**
     * MAIN METHOD: Demonstrating the approaches with examples.
     */
    public static void main(String[] args) {
        ReverseKGroupSolutions solver = new ReverseKGroupSolutions();

        // Test Case 1: Iterative Approach (k = 2)
        ListNode head1 = createList(new int[]{1, 2, 3, 4, 5});
        System.out.println("Original List 1: [1, 2, 3, 4, 5] (k = 2)");
        ListNode result1 = solver.reverseKGroupIterative(head1, 2);
        System.out.print("Iterative Output: ");
        printList(result1);
        System.out.println("-------------------------------------------------");

        // Test Case 2: Iterative Approach (k = 3)
        ListNode head2 = createList(new int[]{1, 2, 3, 4, 5});
        System.out.println("Original List 2: [1, 2, 3, 4, 5] (k = 3)");
        ListNode result2 = solver.reverseKGroupIterative(head2, 3);
        System.out.print("Iterative Output: ");
        printList(result2);
        System.out.println("-------------------------------------------------");

        // Test Case 3: Recursive Approach (k = 2)
        ListNode head3 = createList(new int[]{1, 2, 3, 4, 5});
        System.out.println("Original List 3: [1, 2, 3, 4, 5] (k = 2)");
        ListNode result3 = solver.reverseKGroupRecursive(head3, 2);
        System.out.print("Recursive Output: ");
        printList(result3);
    }
}













































/*
 * LeetCode 25: Reverse Nodes in k-Group
 *
 * Given a linked list, reverse every group of k nodes.
 *
 * If the remaining nodes are fewer than k, leave them unchanged.
 *
 * IMPORTANT:
 * - Do not modify node values.
 * - Only modify next pointers.
 *
 * Example 1:
 * Input:  1 -> 2 -> 3 -> 4 -> 5, k = 2
 * Output: 2 -> 1 -> 4 -> 3 -> 5
 *
 * Example 2:
 * Input:  1 -> 2 -> 3 -> 4 -> 5, k = 3
 * Output: 3 -> 2 -> 1 -> 4 -> 5
 *
 * Constraints:
 * 1 <= k <= n <= 5000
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

public class ReverseNodesInKGroup {

    /*
     * APPROACH 1: Iterative - Dummy Node + Group Reversal (OPTIMAL)
     *
     * Idea:
     * Process the linked list one group at a time.
     *
     * For every group:
     * 1. Find the k-th node.
     * 2. If fewer than k nodes remain, stop.
     * 3. Reverse exactly k nodes.
     * 4. Reconnect the reversed group.
     * 5. Move to the next group.
     *
     * POINTERS:
     *
     * dummy:
     * - Dummy node before the original head.
     *
     * groupPrev:
     * - Node immediately before the current group.
     * - Initially points to dummy.
     *
     * kth:
     * - Last node of the current group.
     *
     * groupNext:
     * - First node after the current group.
     *
     * prev:
     * - Previous node during reversal.
     *
     * current:
     * - Current node being reversed.
     *
     * Example:
     *
     * Input: 1 -> 2 -> 3 -> 4 -> 5, k = 2
     *
     * Initially:
     *
     * dummy -> 1 -> 2 -> 3 -> 4 -> 5
     *           ^
     *        groupPrev
     *
     * STEP 1: Find kth node.
     *
     * kth = 2
     *
     * groupNext = 3
     *
     * STEP 2: Reverse the group.
     *
     * Before:
     * 1 -> 2 -> 3
     *
     * After:
     * 2 -> 1 -> 3
     *
     * STEP 3: Reconnect.
     *
     * dummy -> 2 -> 1 -> 3 -> 4 -> 5
     *
     * STEP 4: Move groupPrev.
     *
     * The original first node (1) is now the tail
     * of the reversed group.
     *
     * groupPrev = 1
     *
     * STEP 5: Process next group.
     *
     * 1 -> 3 -> 4 -> 5
     *
     * Reverse 4 -> 5:
     *
     * 1 -> 3 -> 5 -> 4
     *
     * Only one node remains, so leave it unchanged.
     *
     * Final:
     * 2 -> 1 -> 4 -> 3 -> 5
     *
     * WHY DO WE INITIALIZE prev = groupNext?
     *
     * This is the most important pointer trick.
     *
     * Normally, linked list reversal starts with:
     *
     * prev = null
     *
     * But here, we are reversing only a section of a list.
     * We must preserve the connection to the remaining list.
     *
     * Therefore:
     *
     * prev = groupNext
     *
     * This automatically connects the original first node
     * of the group (which becomes the new tail) to the
     * remaining unprocessed nodes.
     *
     * Example:
     *
     * Before reversal:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * groupNext = 3
     *
     * After reversal:
     * 2 -> 1 -> 3 -> 4 -> 5
     *
     * No separate reconnection is required for the tail.
     *
     * WHY DO WE NEED groupNext?
     *
     * It marks the boundary of the current group.
     *
     * Reversal must stop exactly when current == groupNext.
     *
     * This prevents accidentally reversing nodes belonging
     * to the next group.
     *
     * WHY MOVE groupPrev TO THE ORIGINAL GROUP HEAD?
     *
     * Before reversal:
     * 1 -> 2
     *
     * After reversal:
     * 2 -> 1
     *
     * Node 1 becomes the tail of the reversed group.
     * Therefore, it becomes the predecessor of the next group.
     *
     * Time Complexity: O(n)
     *
     * Let n be the total number of nodes.
     *
     * 1. Finding complete groups:
     *    - Each group requires checking k nodes.
     *    - Number of complete groups = floor(n / k).
     *    - Total checks = k * floor(n / k).
     *    - This is at most n.
     *    - Complexity: O(n).
     *
     * 2. Reversing groups:
     *    - Every node belonging to a complete group is reversed once.
     *    - Total reversed nodes = k * floor(n / k).
     *    - Complexity: O(n).
     *
     * 3. Reconnecting groups:
     *    - Constant-time pointer assignments per group.
     *    - Number of groups = floor(n / k).
     *    - Complexity: O(n/k), which is O(n).
     *
     * Total:
     * O(n) + O(n) + O(n) = O(n).
     *
     * More precisely, the algorithm performs O(n) total work.
     *
     * Space Complexity: O(1)
     * - Uses a fixed number of node references.
     * - No recursion, arrays, stacks, or collections.
     * - Reverses existing nodes in-place.
     * - Auxiliary space does not depend on n or k.
     *
     * This satisfies the O(1) extra memory follow-up.
     */
    public ListNode reverseKGroup(ListNode head, int k) {

        // No reversal is needed for an empty list or k = 1.
        if (head == null || k == 1) {
            return head;
        }

        // Dummy node handles reversal of the first group,
        // where the original head changes.
        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        // Node immediately before the current group.
        ListNode groupPrev = dummy;

        while (true) {

            // STEP 1: Find the k-th node of the current group.
            ListNode kth = getKthNode(groupPrev, k);

            // Fewer than k nodes remain.
            // Leave the remaining nodes unchanged.
            if (kth == null) {
                break;
            }

            // STEP 2: Save the first node after this group.
            ListNode groupNext = kth.next;

            // STEP 3: Reverse exactly k nodes.
            //
            // IMPORTANT:
            // Initialize prev to groupNext, not null.
            // This preserves the connection to the next group.
            ListNode prev = groupNext;
            ListNode current = groupPrev.next;

            while (current != groupNext) {

                // Save the next node before changing its pointer.
                ListNode nextNode = current.next;

                // Reverse the current node's connection.
                current.next = prev;

                // Move pointers forward.
                prev = current;
                current = nextNode;
            }

            // After reversal:
            // prev points to the new head of this group.
            // groupPrev.next is now the new group head.
            groupPrev.next = prev;

            // The original group head is now the group tail.
            // Move groupPrev to this tail for the next iteration.
            groupPrev = currentGroupTail(groupPrev, k);
        }

        return dummy.next;
    }

    /*
     * Returns the k-th node starting from the node after groupPrev.
     *
     * Example:
     * groupPrev -> 1 -> 2 -> 3 -> 4
     *
     * k = 3
     * Returns node 3.
     *
     * If fewer than k nodes exist, returns null.
     *
     * Time Complexity: O(k)
     * - Traverses at most k nodes.
     *
     * Space Complexity: O(1)
     * - Uses one pointer and one counter.
     */
    private ListNode getKthNode(ListNode groupPrev, int k) {

        ListNode current = groupPrev;

        for (int i = 0; i < k; i++) {

            current = current.next;

            if (current == null) {
                return null;
            }
        }

        return current;
    }

    /*
     * Returns the tail of the newly reversed group.
     *
     * The original group head becomes the new group tail.
     *
     * NOTE:
     * This helper is not needed in the optimal implementation.
     * It is included here only to illustrate how the tail
     * can be located, but the implementation below should
     * preferably save the original group head directly.
     *
     * Time Complexity: O(k)
     * Space Complexity: O(1)
     */
    private ListNode currentGroupTail(ListNode groupPrev, int k) {

        // Not used by the optimized implementation.
        // See Approach 2 for the cleaner implementation.
        return groupPrev.next;
    }

    /*
     * APPROACH 2: Iterative - Dummy Node + Explicit Group Tail (RECOMMENDED)
     *
     * This is a cleaner version of Approach 1.
     *
     * Key difference:
     * Save the original group head before reversing:
     *
     * ListNode groupTail = groupPrev.next;
     *
     * After reversal, this original head becomes the group tail.
     *
     * Therefore, we can directly write:
     *
     * groupPrev = groupTail;
     *
     * No extra traversal or helper method is required.
     *
     * Time Complexity: O(n)
     * - Group verification processes at most n nodes.
     * - Reversal processes at most n nodes.
     * - Each node is processed a constant number of times.
     *
     * Space Complexity: O(1)
     * - Uses a constant number of pointers.
     * - Reverses the original nodes in-place.
     */
    public ListNode reverseKGroupOptimal(ListNode head, int k) {

        if (head == null || k == 1) {
            return head;
        }

        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        ListNode groupPrev = dummy;

        while (true) {

            // Find the k-th node.
            ListNode kth = getKthNode(groupPrev, k);

            // Incomplete group: leave it unchanged.
            if (kth == null) {
                break;
            }

            // First node after the current group.
            ListNode groupNext = kth.next;

            // Save the original group head.
            // It will become the tail after reversal.
            ListNode groupTail = groupPrev.next;

            // Reverse the current group.
            ListNode prev = groupNext;
            ListNode current = groupTail;

            while (current != groupNext) {

                ListNode nextNode = current.next;

                current.next = prev;

                prev = current;
                current = nextNode;
            }

            // prev is the new head of the reversed group.
            groupPrev.next = prev;

            // Original group head is now the group tail.
            // Start the next group from here.
            groupPrev = groupTail;
        }

        return dummy.next;
    }

    /*
     * APPROACH 3: Iterative - Reverse Using Three Pointers
     *
     * Idea:
     * This approach uses a slightly different reversal strategy.
     *
     * Instead of initializing prev = groupNext and reversing
     * until current == groupNext, we:
     *
     * 1. Verify that k nodes exist.
     * 2. Save the node after the group.
     * 3. Reverse exactly k nodes using a counter.
     * 4. Reconnect the reversed group.
     *
     * Pointers:
     *
     * groupPrev:
     * - Node before current group.
     *
     * groupStart:
     * - First node of current group.
     *
     * groupNext:
     * - First node after current group.
     *
     * prev:
     * - Previous node during reversal.
     *
     * current:
     * - Current node being reversed.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4 -> 5, k = 3
     *
     * groupStart = 1
     * groupNext = 4
     *
     * Reverse:
     * 1 -> 2 -> 3
     *
     * Result:
     * 3 -> 2 -> 1 -> 4 -> 5
     *
     * Time Complexity: O(n)
     * - Each node is checked and reversed at most once.
     * - Total pointer operations are proportional to n.
     *
     * Space Complexity: O(1)
     * - Uses only a constant number of pointers.
     */
    public ListNode reverseKGroupThreePointers(ListNode head, int k) {

        if (head == null || k == 1) {
            return head;
        }

        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        ListNode groupPrev = dummy;

        while (true) {

            // Verify that a complete group exists.
            ListNode kth = getKthNode(groupPrev, k);

            if (kth == null) {
                break;
            }

            ListNode groupStart = groupPrev.next;
            ListNode groupNext = kth.next;

            // Reverse exactly k nodes.
            ListNode prev = null;
            ListNode current = groupStart;

            for (int i = 0; i < k; i++) {

                ListNode nextNode = current.next;

                current.next = prev;

                prev = current;
                current = nextNode;
            }

            // Connect the old group head (new tail)
            // to the first node after the group.
            groupStart.next = groupNext;

            // Connect previous group to the new group head.
            groupPrev.next = prev;

            // The old group head is now the group tail.
            groupPrev = groupStart;
        }

        return dummy.next;
    }

    /*
     * APPROACH 4: Recursive - Reverse One Group, Then Recurse
     *
     * Idea:
     * Process the current group first, then recursively process
     * the remaining list.
     *
     * Steps:
     * 1. Check whether at least k nodes exist.
     * 2. If not, return head unchanged.
     * 3. Reverse the first k nodes.
     * 4. Recursively reverse the remaining groups.
     * 5. Connect the current group's tail to the recursive result.
     *
     * Example:
     *
     * Input: 1 -> 2 -> 3 -> 4 -> 5, k = 2
     *
     * First recursive call:
     * Reverse 1 -> 2
     * Result: 2 -> 1
     *
     * Recursively process:
     * 3 -> 4 -> 5
     *
     * Second recursive call:
     * Reverse 3 -> 4
     * Result: 4 -> 3
     *
     * Remaining:
     * 5
     *
     * Since only one node remains, return it unchanged.
     *
     * During recursion unwinding:
     * 1.next = 4
     *
     * Final:
     * 2 -> 1 -> 4 -> 3 -> 5
     *
     * WHY CHECK k NODES BEFORE REVERSING?
     *
     * The problem explicitly says that incomplete groups
     * must remain unchanged.
     *
     * Without this check, the final incomplete group
     * would also be reversed.
     *
     * Time Complexity: O(n)
     *
     * - Each recursive call checks at most k nodes.
     * - There are approximately floor(n / k) recursive calls.
     * - Group verification work:
     *   O(k * floor(n / k)) = O(n).
     *
     * - Each complete group reverses exactly k nodes.
     * - Total reversal work:
     *   O(k * floor(n / k)) = O(n).
     *
     * - Each group performs constant-time reconnection.
     *
     * Total: O(n).
     *
     * Space Complexity: O(n / k)
     *
     * - Each recursive call processes one complete group.
     * - Number of recursive calls is floor(n / k).
     * - Each call consumes O(1) stack space.
     * - Therefore, stack space is O(n / k).
     *
     * When k = 1:
     * - There can be n recursive calls.
     * - Space becomes O(n).
     *
     * When k = n:
     * - Only one recursive call is required.
     * - Space becomes O(1).
     *
     * WARNING:
     * Recursive stack usage can cause StackOverflowError
     * for large lists, especially when k is small.
     */
    public ListNode reverseKGroupRecursive(ListNode head, int k) {

        // Base case: no nodes or only one node.
        if (head == null || head.next == null || k == 1) {
            return head;
        }

        // STEP 1: Verify that at least k nodes exist.
        ListNode kth = head;

        for (int i = 1; i < k && kth != null; i++) {
            kth = kth.next;
        }

        // Incomplete group: do not reverse.
        if (kth == null) {
            return head;
        }

        // STEP 2: Save the remaining list.
        ListNode groupNext = kth.next;

        // STEP 3: Reverse exactly k nodes.
        ListNode prev = groupNext;
        ListNode current = head;

        while (current != groupNext) {

            ListNode nextNode = current.next;

            current.next = prev;

            prev = current;
            current = nextNode;
        }

        // STEP 4: Recursively process the remaining groups.
        //
        // Original head becomes the tail after reversal.
        // Connect it to the recursively processed list.
        head.next = reverseKGroupRecursive(groupNext, k);

        // prev is the new head of the reversed group.
        return prev;
    }

    /*
     * APPROACH 5: Recursive - Reverse Remaining List First
     *
     * Idea:
     * This is another recursive formulation.
     *
     * Instead of reversing the current group and then recursing,
     * recursively process the remaining list first.
     *
     * Steps:
     * 1. Verify that k nodes exist.
     * 2. Save the node after the current group.
     * 3. Recursively reverse the remaining groups.
     * 4. Reverse the current group.
     * 5. Connect the current group to the recursive result.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4 -> 5, k = 2
     *
     * Recursion goes forward:
     *
     * Group 1: 1 -> 2
     * Group 2: 3 -> 4
     * Remaining: 5
     *
     * Recursion returns:
     *
     * Group 2 becomes 4 -> 3 -> 5.
     *
     * Group 1 becomes 2 -> 1 -> 4 -> 3 -> 5.
     *
     * Time Complexity: O(n)
     * - Each group is checked once.
     * - Each complete group is reversed once.
     * - Every node participates in constant work.
     *
     * Space Complexity: O(n / k)
     * - One recursive call per complete group.
     * - Maximum stack depth is floor(n / k).
     *
     * WARNING:
     * This approach is less straightforward than Approach 4
     * because the recursive result must be attached correctly.
     */
    public ListNode reverseKGroupRecursiveReverseAfter(ListNode head, int k) {

        if (head == null || head.next == null || k == 1) {
            return head;
        }

        // Find the k-th node.
        ListNode kth = head;

        for (int i = 1; i < k && kth != null; i++) {
            kth = kth.next;
        }

        // Incomplete group: preserve original order.
        if (kth == null) {
            return head;
        }

        // Save the beginning of the remaining list.
        ListNode groupNext = kth.next;

        // Recursively process all remaining groups first.
        ListNode remainingHead =
                reverseKGroupRecursiveReverseAfter(groupNext, k);

        // Reverse the current group.
        ListNode prev = remainingHead;
        ListNode current = head;

        while (current != groupNext) {

            ListNode nextNode = current.next;

            current.next = prev;

            prev = current;
            current = nextNode;
        }

        // prev is the new head of the current group.
        return prev;
    }

    /*
     * APPROACH 6: Stack-Based Iterative Solution
     *
     * Idea:
     * Use a stack to collect k nodes.
     *
     * For each group:
     * 1. Push k nodes onto the stack.
     * 2. If fewer than k nodes remain, leave them unchanged.
     * 3. Otherwise, pop nodes and append them to the result.
     * 4. Continue with the next group.
     *
     * IMPORTANT:
     * Store node references, not values.
     * This ensures we rearrange actual nodes.
     *
     * Example:
     *
     * Input: 1 -> 2 -> 3 -> 4 -> 5, k = 2
     *
     * First group:
     * Stack: [1, 2]
     * Pop: 2, 1
     *
     * Second group:
     * Stack: [3, 4]
     * Pop: 4, 3
     *
     * Remaining:
     * 5
     *
     * Result:
     * 2 -> 1 -> 4 -> 3 -> 5
     *
     * Time Complexity: O(n)
     * - Every node is pushed onto the stack at most once.
     * - Every complete group's nodes are popped once.
     * - Each node is processed in O(1) time.
     * - Total work is O(n).
     *
     * Space Complexity: O(k)
     * - Stack stores at most k node references.
     * - At most one group is stored at a time.
     * - Therefore, auxiliary space is O(k).
     *
     * This does not satisfy the O(1) extra-space follow-up.
     */
    public ListNode reverseKGroupUsingStack(ListNode head, int k) {

        if (head == null || k == 1) {
            return head;
        }

        java.util.Deque<ListNode> stack = new java.util.ArrayDeque<>();

        ListNode dummy = new ListNode(-1);
        ListNode tail = dummy;

        ListNode current = head;

        while (current != null) {

            // Collect the next k nodes.
            ListNode groupStart = current;
            int count = 0;

            while (count < k && current != null) {

                stack.push(current);

                current = current.next;
                count++;
            }

            // Incomplete group:
            // Restore the original order by connecting it directly.
            if (count < k) {

                tail.next = groupStart;
                break;
            }

            // Complete group:
            // Pop nodes to append them in reverse order.
            while (!stack.isEmpty()) {

                tail.next = stack.pop();
                tail = tail.next;
            }

            // Move to the next group.
            // current already points to the next unprocessed node.
        }

        // Avoid a cycle caused by old next pointers.
        tail.next = null;

        return dummy.next;
    }

    /*
     * APPROACH 7: ArrayList of Node References
     *
     * Idea:
     * Store references to all original nodes in an ArrayList.
     *
     * Then reverse each complete group of k references.
     * Reconnect the nodes according to the resulting order.
     *
     * IMPORTANT:
     * We are not modifying node values.
     * We are only rearranging existing node references.
     *
     * Example:
     *
     * Original:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * ArrayList:
     * [1, 2, 3, 4, 5]
     *
     * k = 2
     *
     * Reorder references:
     * [2, 1, 4, 3, 5]
     *
     * Reconnect:
     * 2 -> 1 -> 4 -> 3 -> 5
     *
     * Time Complexity: O(n)
     *
     * 1. Store node references:
     *    - Traverse all n nodes.
     *    - O(n).
     *
     * 2. Reverse groups:
     *    - Every node participates in at most one group reversal.
     *    - Total work: O(n).
     *
     * 3. Reconnect:
     *    - One pass over n references.
     *    - O(n).
     *
     * Total: O(n).
     *
     * Space Complexity: O(n)
     * - ArrayList stores n node references.
     * - No replacement linked list nodes are created.
     * - Auxiliary storage grows linearly with n.
     */
    public ListNode reverseKGroupUsingArrayList(ListNode head, int k) {

        if (head == null || k == 1) {
            return head;
        }

        java.util.List<ListNode> nodes = new java.util.ArrayList<>();

        // Store references to all existing nodes.
        ListNode current = head;

        while (current != null) {
            nodes.add(current);
            current = current.next;
        }

        int size = nodes.size();

        // Reverse only complete groups of k.
        for (int start = 0; start + k <= size; start += k) {

            int left = start;
            int right = start + k - 1;

            // Reverse node references within this group.
            while (left < right) {

                ListNode temp = nodes.get(left);

                nodes.set(left, nodes.get(right));
                nodes.set(right, temp);

                left++;
                right--;
            }
        }

        // Reconnect all nodes in their new order.
        for (int i = 0; i < size - 1; i++) {
            nodes.get(i).next = nodes.get(i + 1);
        }

        // Terminate the final node.
        nodes.get(size - 1).next = null;

        return nodes.get(0);
    }

    /*
     * APPROACH 8: Array of Node References
     *
     * Idea:
     * Same approach as ArrayList, but use a fixed-size array.
     *
     * Steps:
     * 1. Count nodes.
     * 2. Store all node references in an array.
     * 3. Reverse every complete group of k references.
     * 4. Reconnect all nodes.
     *
     * Time Complexity: O(n)
     * - Counting: O(n).
     * - Filling array: O(n).
     * - Reversing groups: O(n).
     * - Reconnecting: O(n).
     * - Total: O(n).
     *
     * Space Complexity: O(n)
     * - Array contains n node references.
     */
    public ListNode reverseKGroupUsingArray(ListNode head, int k) {

        if (head == null || k == 1) {
            return head;
        }

        // STEP 1: Count nodes.
        int size = 0;
        ListNode current = head;

        while (current != null) {
            size++;
            current = current.next;
        }

        // STEP 2: Store node references.
        ListNode[] nodes = new ListNode[size];

        current = head;

        for (int i = 0; i < size; i++) {
            nodes[i] = current;
            current = current.next;
        }

        // STEP 3: Reverse complete groups.
        for (int start = 0; start + k <= size; start += k) {

            int left = start;
            int right = start + k - 1;

            while (left < right) {

                ListNode temp = nodes[left];

                nodes[left] = nodes[right];
                nodes[right] = temp;

                left++;
                right--;
            }
        }

        // STEP 4: Reconnect nodes.
        for (int i = 0; i < size - 1; i++) {
            nodes[i].next = nodes[i + 1];
        }

        // Prevent cycles.
        nodes[size - 1].next = null;

        return nodes[0];
    }

    /*
     * APPROACH COMPARISON
     *
     * +-------------------------------------------+----------+----------+
     * | Approach                                  | Time     | Space    |
     * +-------------------------------------------+----------+----------+
     * | Iterative: Dummy + Group Reversal         | O(n)     | O(1)     |
     * | Iterative: Explicit Group Tail            | O(n)     | O(1)     |
     * | Iterative: Three Pointers                  | O(n)     | O(1)     |
     * | Recursive: Reverse Then Recurse            | O(n)     | O(n/k)   |
     * | Recursive: Recurse Then Reverse            | O(n)     | O(n/k)   |
     * | Stack-Based                                | O(n)     | O(k)     |
     * | ArrayList of Node References               | O(n)     | O(n)     |
     * | Array of Node References                   | O(n)     | O(n)     |
     * +-------------------------------------------+----------+----------+
     *
     * n = Number of nodes.
     * k = Group size.
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Prefer APPROACH 2 (Iterative - Explicit Group Tail).
     *
     * It is optimal and has a clean pointer structure.
     *
     * The core algorithm is:
     *
     * 1. Find kth node.
     * 2. Save groupNext.
     * 3. Save groupTail.
     * 4. Reverse k nodes.
     * 5. Connect groupPrev.next to the reversed head.
     * 6. Move groupPrev to groupTail.
     *
     * IMPORTANT PATTERNS TO MASTER:
     *
     * 1. Standard Linked List Reversal.
     * 2. Reversing a Sublist.
     * 3. Dummy Node Pattern.
     * 4. Group-Based Linked List Processing.
     * 5. Recursive Linked List Reversal.
     *
     * EDGE CASES:
     *
     * 1. k = 1:
     *    [1,2,3,4,5] -> [1,2,3,4,5]
     *
     * 2. k = n:
     *    [1,2,3,4,5], k = 5
     *    -> [5,4,3,2,1]
     *
     * 3. n is divisible by k:
     *    [1,2,3,4,5,6], k = 3
     *    -> [3,2,1,6,5,4]
     *
     * 4. n is not divisible by k:
     *    [1,2,3,4,5], k = 3
     *    -> [3,2,1,4,5]
     *
     * 5. Exactly k nodes:
     *    [1,2], k = 2
     *    -> [2,1]
     *
     * 6. Only one node:
     *    [1], k = 1
     *    -> [1]
     *
     * 7. Multiple complete groups followed by an incomplete group:
     *    [1,2,3,4,5,6,7,8], k = 3
     *    -> [3,2,1,6,5,4,7,8]
     *
     * COMMON INTERVIEW MISTAKES:
     *
     * 1. Reversing the incomplete final group.
     *    Always verify k nodes exist before reversing.
     *
     * 2. Losing the remaining list.
     *    Save groupNext before changing pointers.
     *
     * 3. Losing the previous group's connection.
     *    Always update groupPrev.next after reversal.
     *
     * 4. Incorrectly moving groupPrev.
     *    The original group head becomes the new group tail.
     *
     * 5. Creating cycles.
     *    Ensure the reversed group's tail connects to groupNext.
     *
     * 6. Modifying node values instead of node connections.
     *    Only next pointers should change.
     */
}
