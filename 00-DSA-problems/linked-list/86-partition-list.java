/*
 * Given the head of a linked list and a value x, partition it such that all
 * nodes less than x come before nodes greater than or equal to x.
 * 
 * You should preserve the original relative order of the nodes in each of the
 * two partitions.
 * 
 * Example 1:
 * Input: head = [1,4,3,2,5,2], x = 3
 * Output: [1,2,2,4,3,5]
 * 
 * Example 2:
 * Input: head = [2,1], x = 2
 * Output: [1,2]
 */

/**
 * Definition for singly-linked list.
 */
class ListNode {
    int val;
    ListNode next;

    ListNode() {
    }

    ListNode(int val) {
        this.val = val;
    }

    ListNode(int val, ListNode next) {
        this.val = val;
        this.next = next;
    }
}

class Solution {
    /**
     * Two-pointer approach with separate lists (Recommended)
     * Time Complexity: O(n) where n is the number of nodes
     * Space Complexity: O(1) - only using constant extra space
     */
    public ListNode partition(ListNode head, int x) {
        // Create two dummy nodes for the two partitions
        ListNode smallerHead = new ListNode(0); // For nodes < x
        ListNode greaterHead = new ListNode(0); // For nodes >= x

        // Pointers to build the two lists
        ListNode smaller = smallerHead;
        ListNode greater = greaterHead;

        // Traverse the original list
        ListNode current = head;
        while (current != null) {
            if (current.val < x) {
                smaller.next = current;
                smaller = smaller.next;
            } else {
                greater.next = current;
                greater = greater.next;
            }
            current = current.next;
        }

        // Connect the two lists
        greater.next = null; // End the greater list
        smaller.next = greaterHead.next; // Connect smaller list to greater list

        return smallerHead.next;
    }

    /**
     * Alternative implementation with clearer variable names
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */
    public ListNode partitionAlternative(ListNode head, int x) {
        if (head == null)
            return head;

        // Create dummy heads for both partitions
        ListNode beforeDummy = new ListNode(0);
        ListNode afterDummy = new ListNode(0);

        // Track current nodes in both partitions
        ListNode before = beforeDummy;
        ListNode after = afterDummy;

        // Partition the original list
        while (head != null) {
            if (head.val < x) {
                before.next = head;
                before = before.next;
            } else {
                after.next = head;
                after = after.next;
            }
            head = head.next;
        }

        // Terminate the after list and connect the partitions
        after.next = null;
        before.next = afterDummy.next;

        return beforeDummy.next;
    }

    /**
     * In-place partition using insertion approach
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */
    public ListNode partitionInPlace(ListNode head, int x) {
        if (head == null || head.next == null)
            return head;

        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode insertPos = dummy; // Position where next small element should be inserted
        ListNode prev = dummy;
        ListNode curr = head;

        while (curr != null) {
            if (curr.val < x) {
                if (insertPos.next != curr) {
                    // Remove curr from its current position
                    prev.next = curr.next;

                    // Insert curr after insertPos
                    curr.next = insertPos.next;
                    insertPos.next = curr;

                    // Update insertPos but keep prev the same for next iteration
                    insertPos = curr;
                    curr = prev.next;
                } else {
                    // curr is already in the correct position
                    insertPos = curr;
                    prev = curr;
                    curr = curr.next;
                }
            } else {
                prev = curr;
                curr = curr.next;
            }
        }

        return dummy.next;
    }

    /**
     * Recursive solution
     * Time Complexity: O(n)
     * Space Complexity: O(n) due to recursion stack
     */
    public ListNode partitionRecursive(ListNode head, int x) {
        if (head == null)
            return null;

        // Recursively partition the rest of the list
        head.next = partitionRecursive(head.next, x);

        // If current node should be moved to the front
        if (head.val < x) {
            return head;
        }

        // Find the first node that is >= x and insert current node before it
        return insertBeforeGreaterOrEqual(head, x);
    }

    private ListNode insertBeforeGreaterOrEqual(ListNode head, int x) {
        if (head == null || head.val < x) {
            return head;
        }

        // Find the first node < x in the rest of the list
        ListNode curr = head.next;
        ListNode prev = head;

        while (curr != null && curr.val >= x) {
            prev = curr;
            curr = curr.next;
        }

        if (curr != null) {
            // Remove curr and insert it at the beginning
            prev.next = curr.next;
            curr.next = head;
            return curr;
        }

        return head;
    }

    /**
     * Solution with detailed tracking of partition boundaries
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */
    public ListNode partitionWithBoundaryTracking(ListNode head, int x) {
        if (head == null)
            return head;

        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode smallerTail = dummy; // Tail of nodes < x
        ListNode current = head;
        ListNode prev = dummy;

        // First pass: move all nodes < x to the front
        while (current != null) {
            if (current.val < x) {
                if (prev != smallerTail) {
                    // Remove current from its position
                    prev.next = current.next;

                    // Insert after smallerTail
                    current.next = smallerTail.next;
                    smallerTail.next = current;

                    // Update smallerTail
                    smallerTail = current;

                    // Current moves to prev.next (don't update prev)
                    current = prev.next;
                } else {
                    // Current is already in correct position
                    smallerTail = current;
                    prev = current;
                    current = current.next;
                }
            } else {
                prev = current;
                current = current.next;
            }
        }

        return dummy.next;
    }

    /**
     * Helper method to create a linked list from array (for testing)
     */
    public static ListNode createList(int[] arr) {
        if (arr.length == 0)
            return null;

        ListNode head = new ListNode(arr[0]);
        ListNode curr = head;
        for (int i = 1; i < arr.length; i++) {
            curr.next = new ListNode(arr[i]);
            curr = curr.next;
        }
        return head;
    }

    /**
     * Helper method to print linked list (for testing)
     */
    public static void printList(ListNode head) {
        if (head == null) {
            System.out.println("[]");
            return;
        }

        System.out.print("[");
        ListNode curr = head;
        while (curr != null) {
            System.out.print(curr.val);
            if (curr.next != null) {
                System.out.print(",");
            }
            curr = curr.next;
        }
        System.out.println("]");
    }

    /**
     * Helper method to convert linked list to array (for verification)
     */
    public static int[] listToArray(ListNode head) {
        java.util.List<Integer> result = new java.util.ArrayList<>();
        ListNode curr = head;
        while (curr != null) {
            result.add(curr.val);
            curr = curr.next;
        }
        return result.stream().mapToInt(i -> i).toArray();
    }

    /**
     * Helper method to verify partition correctness
     */
    public static boolean verifyPartition(ListNode head, int x) {
        boolean foundGreaterOrEqual = false;
        ListNode curr = head;

        while (curr != null) {
            if (curr.val >= x) {
                foundGreaterOrEqual = true;
            } else if (foundGreaterOrEqual) {
                // Found a smaller value after a greater/equal value
                return false;
            }
            curr = curr.next;
        }
        return true;
    }

    /**
     * Test the solution
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test Case 1: [1,4,3,2,5,2], x = 3
        // Expected: [1,2,2,4,3,5]
        System.out.println("Test Case 1:");
        int[] arr1 = { 1, 4, 3, 2, 5, 2 };
        ListNode head1 = createList(arr1);
        System.out.print("Original: ");
        printList(head1);

        ListNode result1 = solution.partition(head1, 3);
        System.out.print("After partition (x=3): ");
        printList(result1);
        System.out.println("Valid partition: " + verifyPartition(result1, 3));
        System.out.println();

        // Test Case 2: [2,1], x = 2
        // Expected: [1,2]
        System.out.println("Test Case 2:");
        int[] arr2 = { 2, 1 };
        ListNode head2 = createList(arr2);
        System.out.print("Original: ");
        printList(head2);

        ListNode result2 = solution.partitionAlternative(head2, 2);
        System.out.print("After partition (x=2): ");
        printList(result2);
        System.out.println("Valid partition: " + verifyPartition(result2, 2));
        System.out.println();

        // Test Case 3: All elements less than x [1,2,3], x = 5
        // Expected: [1,2,3]
        System.out.println("Test Case 3 (All elements < x):");
        int[] arr3 = { 1, 2, 3 };
        ListNode head3 = createList(arr3);
        System.out.print("Original: ");
        printList(head3);

        ListNode result3 = solution.partition(head3, 5);
        System.out.print("After partition (x=5): ");
        printList(result3);
        System.out.println("Valid partition: " + verifyPartition(result3, 5));
        System.out.println();

        // Test Case 4: All elements >= x [4,5,6], x = 3
        // Expected: [4,5,6]
        System.out.println("Test Case 4 (All elements >= x):");
        int[] arr4 = { 4, 5, 6 };
        ListNode head4 = createList(arr4);
        System.out.print("Original: ");
        printList(head4);

        ListNode result4 = solution.partitionInPlace(head4, 3);
        System.out.print("After partition (x=3): ");
        printList(result4);
        System.out.println("Valid partition: " + verifyPartition(result4, 3));
        System.out.println();

        // Test Case 5: Single element [1], x = 2
        // Expected: [1]
        System.out.println("Test Case 5 (Single element):");
        int[] arr5 = { 1 };
        ListNode head5 = createList(arr5);
        System.out.print("Original: ");
        printList(head5);

        ListNode result5 = solution.partition(head5, 2);
        System.out.print("After partition (x=2): ");
        printList(result5);
        System.out.println("Valid partition: " + verifyPartition(result5, 2));
        System.out.println();

        // Test Case 6: Already partitioned [1,2,4,5], x = 3
        // Expected: [1,2,4,5]
        System.out.println("Test Case 6 (Already partitioned):");
        int[] arr6 = { 1, 2, 4, 5 };
        ListNode head6 = createList(arr6);
        System.out.print("Original: ");
        printList(head6);

        ListNode result6 = solution.partitionWithBoundaryTracking(head6, 3);
        System.out.print("After partition (x=3): ");
        printList(result6);
        System.out.println("Valid partition: " + verifyPartition(result6, 3));
        System.out.println();

        // Test Case 7: Complex case [3,1,4,1,5,9,2,6], x = 3
        // Expected: [1,1,2,3,4,5,9,6]
        System.out.println("Test Case 7 (Complex case):");
        int[] arr7 = { 3, 1, 4, 1, 5, 9, 2, 6 };
        ListNode head7 = createList(arr7);
        System.out.print("Original: ");
        printList(head7);

        ListNode result7 = solution.partition(head7, 3);
        System.out.print("After partition (x=3): ");
        printList(result7);
        System.out.println("Valid partition: " + verifyPartition(result7, 3));
    }

}

























































/*
 * LeetCode 86: Partition List
 *
 * Given the head of a linked list and an integer x, partition it
 * such that all nodes with values LESS THAN x come before nodes
 * with values GREATER THAN OR EQUAL TO x.
 *
 * IMPORTANT:
 * - Preserve the original relative order of nodes in each partition.
 * - Do not modify node values.
 * - Only modify next pointers.
 *
 * Example 1:
 *
 * Input:  head = [1,4,3,2,5,2], x = 3
 * Output: [1,2,2,4,3,5]
 *
 * Example 2:
 *
 * Input:  head = [2,1], x = 2
 * Output: [1,2]
 *
 * Example 3:
 *
 * Input:  head = [1,2,3,4,5], x = 3
 * Output: [1,2,3,4,5]
 *
 * Node Definition:
 *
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

public class PartitionList {

    /*
     * ============================================================
     * APPROACH 1: TWO DUMMY NODES + TWO LINKED LISTS (OPTIMAL)
     * ============================================================
     *
     * Idea:
     *
     * Create two separate linked lists:
     *
     * 1. Small list:
     *    Contains nodes with values < x.
     *
     * 2. Large list:
     *    Contains nodes with values >= x.
     *
     * Maintain two tails:
     *
     * smallTail:
     *    Last node in the small list.
     *
     * largeTail:
     *    Last node in the large list.
     *
     * Traverse the original list:
     *
     * - If current.val < x:
     *      Append current to the small list.
     *
     * - Otherwise:
     *      Append current to the large list.
     *
     * Finally:
     *
     * 1. Connect smallTail.next to largeDummy.next.
     * 2. Set largeTail.next = null.
     * 3. Return smallDummy.next.
     *
     *
     * EXAMPLE:
     *
     * Input:
     * 1 -> 4 -> 3 -> 2 -> 5 -> 2
     *
     * x = 3
     *
     * Initially:
     *
     * Small:
     * smallDummy -> null
     *
     * Large:
     * largeDummy -> null
     *
     *
     * Process 1:
     *
     * 1 < 3
     *
     * Small:
     * 1
     *
     * Large:
     * empty
     *
     *
     * Process 4:
     *
     * 4 >= 3
     *
     * Small:
     * 1
     *
     * Large:
     * 4
     *
     *
     * Process 3:
     *
     * 3 >= 3
     *
     * Small:
     * 1
     *
     * Large:
     * 4 -> 3
     *
     *
     * Process 2:
     *
     * 2 < 3
     *
     * Small:
     * 1 -> 2
     *
     * Large:
     * 4 -> 3
     *
     *
     * Process 5:
     *
     * 5 >= 3
     *
     * Small:
     * 1 -> 2
     *
     * Large:
     * 4 -> 3 -> 5
     *
     *
     * Process 2:
     *
     * 2 < 3
     *
     * Small:
     * 1 -> 2 -> 2
     *
     * Large:
     * 4 -> 3 -> 5
     *
     *
     * FINAL CONNECTION:
     *
     * smallTail.next = largeDummy.next
     *
     * Result:
     *
     * 1 -> 2 -> 2 -> 4 -> 3 -> 5
     *
     *
     * WHY USE TWO DUMMY NODES?
     *
     * Without dummy nodes, we need separate conditions for:
     * - First node in the small list.
     * - First node in the large list.
     *
     * Dummy nodes eliminate these special cases.
     *
     * Both lists can use the same append operation.
     *
     *
     * WHY SET largeTail.next = null?
     *
     * This is extremely important.
     *
     * We are reusing existing nodes.
     *
     * A node's original next pointer might still point to
     * a node that has already been moved to another partition.
     *
     * If we do not terminate the large list, stale connections
     * can create incorrect links or cycles.
     *
     * Therefore:
     *
     * largeTail.next = null;
     *
     * explicitly terminates the second partition.
     *
     *
     * WHY DOES THIS PRESERVE RELATIVE ORDER?
     *
     * We traverse the original list from left to right.
     *
     * Every node is appended to the end of its corresponding list.
     *
     * Therefore, nodes maintain their original relative order.
     *
     * Example:
     *
     * Original small nodes:
     * 1 -> 2 -> 2
     *
     * Original large nodes:
     * 4 -> 3 -> 5
     *
     * Both orders remain unchanged.
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * Let n be the number of nodes.
     *
     * 1. Traversal:
     *    - Every node is visited exactly once.
     *    - Each node requires one comparison.
     *    - O(n).
     *
     * 2. Appending:
     *    - Each append requires a constant number of pointer updates.
     *    - smallTail and largeTail provide direct access to list ends.
     *    - Each append takes O(1).
     *    - Across n nodes: O(n).
     *
     * 3. Final connection:
     *    - Two pointer assignments.
     *    - O(1).
     *
     * Total:
     * O(n) + O(n) + O(1) = O(n).
     *
     *
     * SPACE COMPLEXITY: O(1) AUXILIARY SPACE
     *
     * - Two dummy nodes are created.
     * - Two tail references and one traversal reference are maintained.
     * - No arrays, collections, or replacement nodes are created.
     * - Original nodes are rearranged by changing next pointers.
     *
     * The number of additional references is constant.
     * Therefore, auxiliary space is O(1).
     */
    public ListNode partition(ListNode head, int x) {

        // Dummy heads for the two partitions.
        ListNode smallDummy = new ListNode(-1);
        ListNode largeDummy = new ListNode(-1);

        // Tails point to the last nodes in their respective lists.
        ListNode smallTail = smallDummy;
        ListNode largeTail = largeDummy;

        ListNode current = head;

        while (current != null) {

            // Save the next node before modifying current.next.
            ListNode nextNode = current.next;

            // Detach current from its original connection.
            // This prevents stale links and accidental cycles.
            current.next = null;

            if (current.val < x) {

                // Append to the small partition.
                smallTail.next = current;
                smallTail = current;

            } else {

                // Append to the large/equal partition.
                largeTail.next = current;
                largeTail = current;
            }

            // Continue processing the original list.
            current = nextNode;
        }

        // Connect the small partition to the large partition.
        smallTail.next = largeDummy.next;

        // Explicitly terminate the resulting list.
        largeTail.next = null;

        // Return the actual head, excluding the dummy node.
        return smallDummy.next;
    }


    /*
     * ============================================================
     * APPROACH 2: TWO DUMMY NODES + WITHOUT EXPLICIT DETACHMENT
     * ============================================================
     *
     * Idea:
     *
     * Similar to Approach 1, but we do not immediately set
     * current.next = null.
     *
     * Instead:
     *
     * 1. Save the next node.
     * 2. Append current to the appropriate partition.
     * 3. Continue using the saved next reference.
     * 4. Terminate largeTail.next after traversal.
     *
     * IMPORTANT:
     *
     * We still need to set largeTail.next = null at the end.
     *
     * Why?
     *
     * The final node in the large partition may still have
     * an old next pointer pointing to a node that was moved
     * into the small partition.
     *
     * Explicit termination removes that stale connection.
     *
     *
     * Time Complexity: O(n)
     *
     * - One traversal of all n nodes.
     * - Constant-time append for every node.
     * - Constant-time final connection.
     *
     * Space Complexity: O(1)
     *
     * - Two dummy nodes and a constant number of pointers.
     * - No additional data structures.
     *
     * NOTE:
     * Approach 1 is easier to reason about because every node
     * is detached before being appended.
     */
    public ListNode partitionWithoutDetaching(ListNode head, int x) {

        ListNode smallDummy = new ListNode(-1);
        ListNode largeDummy = new ListNode(-1);

        ListNode smallTail = smallDummy;
        ListNode largeTail = largeDummy;

        ListNode current = head;

        while (current != null) {

            // Preserve the original next node.
            ListNode nextNode = current.next;

            if (current.val < x) {

                smallTail.next = current;
                smallTail = current;

            } else {

                largeTail.next = current;
                largeTail = current;
            }

            // Continue using the saved original connection.
            current = nextNode;
        }

        // Connect both partitions.
        smallTail.next = largeDummy.next;

        // Remove any stale original connection.
        largeTail.next = null;

        return smallDummy.next;
    }


    /*
     * ============================================================
     * APPROACH 3: TWO HEAD/TAIL PAIRS WITHOUT DUMMY NODES
     * ============================================================
     *
     * Idea:
     *
     * Maintain:
     *
     * smallHead, smallTail:
     *    First and last nodes of the small partition.
     *
     * largeHead, largeTail:
     *    First and last nodes of the large partition.
     *
     * When the first node of a partition is encountered:
     * - Initialize its head.
     * - Initialize its tail.
     *
     * For subsequent nodes:
     * - Append to the existing tail.
     *
     * Finally:
     * - Connect smallTail to largeHead.
     * - Return smallHead.
     *
     *
     * WHY IS THIS MORE VERBOSE?
     *
     * Without dummy nodes, we must handle the first node
     * of each partition separately.
     *
     * With dummy nodes, both cases are handled by the same
     * tail.next = current operation.
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * - Every node is processed once.
     * - Every append takes O(1).
     * - Final connection takes O(1).
     *
     * SPACE COMPLEXITY: O(1)
     *
     * - Only four node references and one traversal reference.
     * - No additional collections or replacement nodes.
     */
    public ListNode partitionWithoutDummy(ListNode head, int x) {

        ListNode smallHead = null;
        ListNode smallTail = null;

        ListNode largeHead = null;
        ListNode largeTail = null;

        ListNode current = head;

        while (current != null) {

            // Save next before modifying the current node.
            ListNode nextNode = current.next;

            // Detach current from its original position.
            current.next = null;

            if (current.val < x) {

                // First node in the small partition.
                if (smallHead == null) {
                    smallHead = current;
                    smallTail = current;
                } else {

                    // Append to the existing small partition.
                    smallTail.next = current;
                    smallTail = current;
                }

            } else {

                // First node in the large partition.
                if (largeHead == null) {
                    largeHead = current;
                    largeTail = current;
                } else {

                    // Append to the existing large partition.
                    largeTail.next = current;
                    largeTail = current;
                }
            }

            current = nextNode;
        }

        // If no smaller node exists, return the large partition.
        if (smallHead == null) {
            return largeHead;
        }

        // If no larger/equal node exists, return the small partition.
        if (largeHead == null) {
            return smallHead;
        }

        // Join both partitions.
        smallTail.next = largeHead;

        return smallHead;
    }


    /*
     * ============================================================
     * APPROACH 4: RECURSIVE PARTITION
     * ============================================================
     *
     * Idea:
     *
     * Recursively process the remaining list.
     *
     * Maintain two resulting partitions:
     *
     * small: Nodes with values < x.
     * large: Nodes with values >= x.
     *
     * For each node:
     *
     * 1. Save its original next pointer.
     * 2. Recursively partition the remaining list.
     * 3. Append current to the appropriate partition.
     *
     * This approach is less straightforward because returning
     * two linked lists requires maintaining both heads and tails.
     *
     * We use a helper result object to carry both partitions.
     *
     *
     * EXAMPLE:
     *
     * Input:
     * 1 -> 4 -> 3 -> 2, x = 3
     *
     * Recursive calls reach the end first.
     *
     * During unwinding:
     *
     * Node 2:
     * Small = 2
     *
     * Node 3:
     * Large = 3
     *
     * Node 4:
     * Large = 3 -> 4
     *
     * Node 1:
     * Small = 2 -> 1
     *
     * NOTE:
     * This particular unwinding order reverses relative order.
     * Therefore, this is NOT a stable partition implementation.
     *
     * To preserve stability, nodes must be appended in original
     * order, which is naturally achieved by iterative traversal.
     *
     * This recursive approach is intentionally not included
     * as a valid solution because it violates the problem's
     * relative-order requirement.
     *
     * INTERVIEW NOTE:
     * A recursive solution is possible with a more elaborate
     * result structure, but it adds O(n) stack space and offers
     * no advantage over the iterative solution.
     */


    /*
     * ============================================================
     * APPROACH 5: ARRAYLIST OF NODE REFERENCES
     * ============================================================
     *
     * Idea:
     *
     * Store all existing node references in two ArrayLists:
     *
     * smallNodes:
     *    Nodes with values < x.
     *
     * largeNodes:
     *    Nodes with values >= x.
     *
     * Then reconnect nodes in the following order:
     *
     * smallNodes followed by largeNodes.
     *
     * IMPORTANT:
     * Store node references, not node values.
     *
     * This ensures we rearrange the original nodes rather
     * than creating replacement nodes or modifying values.
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * 1. Traversal:
     *    - Visit all n nodes.
     *    - O(n).
     *
     * 2. Add to ArrayLists:
     *    - Amortized O(1) per insertion.
     *    - Total O(n).
     *
     * 3. Reconnect:
     *    - Process all n stored references.
     *    - O(n).
     *
     * Total: O(n).
     *
     *
     * SPACE COMPLEXITY: O(n)
     *
     * - Every original node reference is stored in one of
     *   the two ArrayLists.
     * - In the worst case, all n references are stored
     *   in one list.
     * - Therefore, auxiliary space is O(n).
     *
     * This is not as memory-efficient as the pointer-based approach.
     */
    public ListNode partitionUsingArrayLists(ListNode head, int x) {

        if (head == null) {
            return null;
        }

        java.util.List<ListNode> smallNodes = new java.util.ArrayList<>();
        java.util.List<ListNode> largeNodes = new java.util.ArrayList<>();

        ListNode current = head;

        // Separate node references into two groups.
        while (current != null) {

            if (current.val < x) {
                smallNodes.add(current);
            } else {
                largeNodes.add(current);
            }

            current = current.next;
        }

        // Connect small nodes first.
        ListNode dummy = new ListNode(-1);
        ListNode tail = dummy;

        for (ListNode node : smallNodes) {

            tail.next = node;
            tail = node;
        }

        // Connect large/equal nodes afterward.
        for (ListNode node : largeNodes) {

            tail.next = node;
            tail = node;
        }

        // Terminate the resulting list.
        tail.next = null;

        return dummy.next;
    }


    /*
     * ============================================================
     * APPROACH 6: ARRAY OF NODE REFERENCES
     * ============================================================
     *
     * Idea:
     *
     * First count nodes and allocate an array.
     *
     * Store references to all nodes in the array.
     *
     * Use two indices:
     *
     * smallIndex:
     *    Next available position for a node < x.
     *
     * largeIndex:
     *    Next available position for a node >= x.
     *
     * A simple stable partition can be performed using two
     * separate arrays or two passes.
     *
     * Here, we use two arrays to preserve relative order.
     *
     * Time Complexity: O(n)
     *
     * - Count nodes: O(n).
     * - Store and partition references: O(n).
     * - Reconnect: O(n).
     *
     * Space Complexity: O(n)
     *
     * - Two arrays together store exactly n node references.
     */
    public ListNode partitionUsingArrays(ListNode head, int x) {

        if (head == null) {
            return null;
        }

        // Count nodes.
        int size = 0;

        ListNode current = head;

        while (current != null) {
            size++;
            current = current.next;
        }

        // Two arrays preserve relative ordering.
        ListNode[] small = new ListNode[size];
        ListNode[] large = new ListNode[size];

        int smallSize = 0;
        int largeSize = 0;

        current = head;

        // Partition node references.
        while (current != null) {

            if (current.val < x) {
                small[smallSize++] = current;
            } else {
                large[largeSize++] = current;
            }

            current = current.next;
        }

        // Reconnect both partitions.
        ListNode dummy = new ListNode(-1);
        ListNode tail = dummy;

        for (int i = 0; i < smallSize; i++) {

            tail.next = small[i];
            tail = small[i];
        }

        for (int i = 0; i < largeSize; i++) {

            tail.next = large[i];
            tail = large[i];
        }

        // Remove stale connections.
        tail.next = null;

        return dummy.next;
    }


    /*
     * ============================================================
     * APPROACH COMPARISON
     * ============================================================
     *
     * +--------------------------------+----------+----------+
     * | Approach                       | Time     | Space    |
     * +--------------------------------+----------+----------+
     * | Two Dummy Nodes                | O(n)     | O(1)     |
     * | Two Dummy Nodes (No Detach)    | O(n)     | O(1)     |
     * | Without Dummy Nodes            | O(n)     | O(1)     |
     * | Recursive                      | O(n)     | O(n)     |
     * | Two ArrayLists                 | O(n)     | O(n)     |
     * | Two Arrays                     | O(n)     | O(n)     |
     * +--------------------------------+----------+----------+
     *
     * NOTE:
     * A recursive implementation can preserve stability, but
     * requires additional tail/head management and O(n) stack.
     * It is not recommended for this problem.
     *
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Use APPROACH 1: Two Dummy Nodes + Two Linked Lists.
     *
     * It is optimal:
     *
     * Time: O(n)
     * Space: O(1)
     *
     * It also provides the clearest explanation of stable
     * linked-list partitioning.
     *
     *
     * IMPORTANT PATTERNS TO MASTER:
     *
     * 1. Dummy Node Pattern:
     *    Simplifies linked-list construction.
     *
     * 2. Multiple Linked Lists:
     *    Build independent lists and combine them.
     *
     * 3. Tail Pointer:
     *    Allows O(1) append operations.
     *
     * 4. Stable Partition:
     *    Preserves relative ordering within each partition.
     *
     * 5. Pointer Detachment:
     *    Save next before modifying current.next.
     *
     *
     * EDGE CASES:
     *
     * 1. Empty list:
     *    null, x = 3
     *    -> null
     *
     * 2. Single node smaller than x:
     *    [1], x = 3
     *    -> [1]
     *
     * 3. Single node greater than or equal to x:
     *    [5], x = 3
     *    -> [5]
     *
     * 4. All nodes smaller than x:
     *    [1,2,1], x = 3
     *    -> [1,2,1]
     *
     * 5. All nodes greater than or equal to x:
     *    [3,4,5], x = 3
     *    -> [3,4,5]
     *
     * 6. All nodes equal to x:
     *    [3,3,3], x = 3
     *    -> [3,3,3]
     *
     * 7. Alternating values:
     *    [1,4,2,5,3,6], x = 4
     *    -> [1,2,3,4,5,6]
     *
     * 8. Duplicate values:
     *    [2,1,2,1,2], x = 2
     *    -> [1,1,2,2,2]
     *
     *
     * COMMON INTERVIEW MISTAKES:
     *
     * 1. Using <= x instead of < x.
     *    The problem requires values strictly smaller than x
     *    in the first partition.
     *
     * 2. Forgetting relative order.
     *    Do not prepend nodes to either partition.
     *    Always append using tail pointers.
     *
     * 3. Forgetting largeTail.next = null.
     *    This can preserve stale links and create cycles.
     *
     * 4. Losing the remaining original list.
     *    Save current.next before modifying current.next.
     *
     * 5. Creating new nodes instead of rearranging existing nodes.
     *    The optimal solution reuses the original nodes.
     */
}
