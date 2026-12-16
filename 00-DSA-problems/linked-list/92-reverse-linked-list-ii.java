/*
 * Given the head of a singly linked list and two integers left and right where
 * left <= right, reverse the nodes of the list from position left to position
 * right, and return the reversed list.
 * 
 * Example 1:
 * Input: head = [1,2,3,4,5], left = 2, right = 4
 * Output: [1,4,3,2,5]
 * 
 * Example 2:
 * Input: head = [5], left = 1, right = 1
 * Output: [5]
 */

// Definition for singly-linked list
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

    // Solution 1: One-pass iterative approach (Recommended)
    // Time Complexity: O(n), Space Complexity: O(1)
    public ListNode reverseBetween(ListNode head, int left, int right) {
        if (head == null || left == right)
            return head;

        // Create dummy node to handle edge case where left = 1
        ListNode dummy = new ListNode(0);
        dummy.next = head;

        // Find the node before the reversal starts
        ListNode prev = dummy;
        for (int i = 0; i < left - 1; i++) {
            prev = prev.next;
        }

        // Start reversing from the left position
        ListNode current = prev.next;

        // Reverse the sublist using the standard reversal technique
        for (int i = 0; i < right - left; i++) {
            ListNode nextNode = current.next;
            current.next = nextNode.next;
            nextNode.next = prev.next;
            prev.next = nextNode;
        }

        return dummy.next;
    }

    // Solution 2: Three-step approach (More intuitive)
    // Time Complexity: O(n), Space Complexity: O(1)
    public ListNode reverseBetweenThreeStep(ListNode head, int left, int right) {
        if (head == null || left == right)
            return head;

        ListNode dummy = new ListNode(0);
        dummy.next = head;

        // Step 1: Find the nodes before and at the start of reversal
        ListNode prevLeft = dummy;
        for (int i = 0; i < left - 1; i++) {
            prevLeft = prevLeft.next;
        }
        ListNode leftNode = prevLeft.next;

        // Step 2: Find the node at the end of reversal
        ListNode rightNode = leftNode;
        for (int i = 0; i < right - left; i++) {
            rightNode = rightNode.next;
        }
        ListNode postRight = rightNode.next;

        // Step 3: Disconnect, reverse, and reconnect
        prevLeft.next = null;
        rightNode.next = null;

        reverseList(leftNode);

        prevLeft.next = rightNode;
        leftNode.next = postRight;

        return dummy.next;
    }

    // Helper method to reverse a complete linked list
    private ListNode reverseList(ListNode head) {
        ListNode prev = null;
        ListNode current = head;

        while (current != null) {
            ListNode nextNode = current.next;
            current.next = prev;
            prev = current;
            current = nextNode;
        }

        return prev;
    }

    // Solution 3: Recursive approach
    // Time Complexity: O(n), Space Complexity: O(n) due to recursion
    private boolean stopReverse = false;
    private ListNode leftPtr;

    public ListNode reverseBetweenRecursive(ListNode head, int left, int right) {
        leftPtr = head;
        recurseAndReverse(head, left, right);
        return head;
    }

    private void recurseAndReverse(ListNode rightPtr, int left, int right) {
        if (right == 1) {
            return;
        }

        rightPtr = rightPtr.next;

        if (left > 1) {
            leftPtr = leftPtr.next;
        }

        recurseAndReverse(rightPtr, left - 1, right - 1);

        if (leftPtr == rightPtr || rightPtr.next == leftPtr) {
            stopReverse = true;
        }

        if (!stopReverse) {
            int temp = leftPtr.val;
            leftPtr.val = rightPtr.val;
            rightPtr.val = temp;

            leftPtr = leftPtr.next;
        }
    }

    // Solution 4: Stack-based approach
    // Time Complexity: O(n), Space Complexity: O(right - left + 1)
    public ListNode reverseBetweenStack(ListNode head, int left, int right) {
        if (head == null || left == right)
            return head;

        java.util.Stack<Integer> stack = new java.util.Stack<>();
        ListNode current = head;

        // Traverse to collect values in the range
        for (int i = 1; i <= right; i++) {
            if (i >= left) {
                stack.push(current.val);
            }
            current = current.next;
        }

        // Traverse again to replace values
        current = head;
        for (int i = 1; i <= right; i++) {
            if (i >= left) {
                current.val = stack.pop();
            }
            current = current.next;
        }

        return head;
    }

    // Solution 5: Array-based approach (for understanding)
    // Time Complexity: O(n), Space Complexity: O(n)
    public ListNode reverseBetweenArray(ListNode head, int left, int right) {
        if (head == null || left == right)
            return head;

        // Convert to array
        java.util.List<Integer> values = new java.util.ArrayList<>();
        ListNode current = head;
        while (current != null) {
            values.add(current.val);
            current = current.next;
        }

        // Reverse the subarray
        int leftIdx = left - 1;
        int rightIdx = right - 1;
        while (leftIdx < rightIdx) {
            int temp = values.get(leftIdx);
            values.set(leftIdx, values.get(rightIdx));
            values.set(rightIdx, temp);
            leftIdx++;
            rightIdx--;
        }

        // Convert back to linked list
        current = head;
        for (int i = 0; i < values.size(); i++) {
            current.val = values.get(i);
            current = current.next;
        }

        return head;
    }
}

// Test class for demonstration and validation
class ReverseBetweenTest {

    // Helper method to create a linked list from an array
    public static ListNode createList(int[] nums) {
        if (nums.length == 0)
            return null;

        ListNode head = new ListNode(nums[0]);
        ListNode current = head;

        for (int i = 1; i < nums.length; i++) {
            current.next = new ListNode(nums[i]);
            current = current.next;
        }

        return head;
    }

    // Helper method to print a linked list
    public static void printList(ListNode head) {
        System.out.print("[");
        ListNode current = head;
        boolean first = true;

        while (current != null) {
            if (!first) {
                System.out.print(",");
            }
            System.out.print(current.val);
            current = current.next;
            first = false;
        }
        System.out.println("]");
    }

    // Helper method to convert linked list to array for validation
    public static int[] listToArray(ListNode head) {
        java.util.List<Integer> result = new java.util.ArrayList<>();
        ListNode current = head;

        while (current != null) {
            result.add(current.val);
            current = current.next;
        }

        return result.stream().mapToInt(i -> i).toArray();
    }

    // Helper method to copy a linked list for testing multiple solutions
    public static ListNode copyList(ListNode head) {
        if (head == null)
            return null;

        ListNode newHead = new ListNode(head.val);
        ListNode current = newHead;
        ListNode original = head.next;

        while (original != null) {
            current.next = new ListNode(original.val);
            current = current.next;
            original = original.next;
        }

        return newHead;
    }

    public static void main(String[] args) {
        MiddleOfTheLinkedListSolution solution = new MiddleOfTheLinkedListSolution();

        // Test Case 1: [1,2,3,4,5], left = 2, right = 4
        System.out.println("=== Test Case 1 ===");
        ListNode list1 = createList(new int[] { 1, 2, 3, 4, 5 });
        System.out.print("Original: ");
        printList(list1);

        ListNode result1 = solution.reverseBetween(copyList(list1), 2, 4);
        System.out.print("Reversed (2,4): ");
        printList(result1);
        System.out.println("Expected: [1,4,3,2,5]");

        // Test Case 2: [5], left = 1, right = 1
        System.out.println("\n=== Test Case 2 ===");
        ListNode list2 = createList(new int[] { 5 });
        System.out.print("Original: ");
        printList(list2);

        ListNode result2 = solution.reverseBetween(copyList(list2), 1, 1);
        System.out.print("Reversed (1,1): ");
        printList(result2);
        System.out.println("Expected: [5]");

        // Test Case 3: Reverse entire list
        System.out.println("\n=== Test Case 3 ===");
        ListNode list3 = createList(new int[] { 1, 2, 3, 4, 5 });
        System.out.print("Original: ");
        printList(list3);

        ListNode result3 = solution.reverseBetween(copyList(list3), 1, 5);
        System.out.print("Reversed (1,5): ");
        printList(result3);
        System.out.println("Expected: [5,4,3,2,1]");

        // Test Case 4: Reverse from beginning
        System.out.println("\n=== Test Case 4 ===");
        ListNode list4 = createList(new int[] { 1, 2, 3, 4, 5 });
        System.out.print("Original: ");
        printList(list4);

        ListNode result4 = solution.reverseBetween(copyList(list4), 1, 3);
        System.out.print("Reversed (1,3): ");
        printList(result4);
        System.out.println("Expected: [3,2,1,4,5]");

        // Test Case 5: Reverse at the end
        System.out.println("\n=== Test Case 5 ===");
        ListNode list5 = createList(new int[] { 1, 2, 3, 4, 5 });
        System.out.print("Original: ");
        printList(list5);

        ListNode result5 = solution.reverseBetween(copyList(list5), 3, 5);
        System.out.print("Reversed (3,5): ");
        printList(result5);
        System.out.println("Expected: [1,2,5,4,3]");

        // Test different approaches on the same input
        System.out.println("\n=== Comparing Different Approaches ===");
        ListNode original = createList(new int[] { 1, 2, 3, 4, 5 });

        ListNode result_iterative = solution.reverseBetween(copyList(original), 2, 4);
        System.out.print("Iterative: ");
        printList(result_iterative);

        ListNode result_threestep = solution.reverseBetweenThreeStep(copyList(original), 2, 4);
        System.out.print("Three-step: ");
        printList(result_threestep);

        ListNode result_stack = solution.reverseBetweenStack(copyList(original), 2, 4);
        System.out.print("Stack-based: ");
        printList(result_stack);

        ListNode result_array = solution.reverseBetweenArray(copyList(original), 2, 4);
        System.out.print("Array-based: ");
        printList(result_array);
    }

}












































class Solution2 {

    public ListNode reverseBetween(ListNode head, int left, int right) {
        if (head == null)
            return null;

        ListNode newListPointer = new ListNode(0);
        ListNode dummyHead = newListPointer;
        ListNode current = head;
        int position = 1;

        // Add nodes before the "left" position
        while (current != null && position < left) {
            dummyHead.next = new ListNode(current.val);
            dummyHead = dummyHead.next;
            current = current.next;
            position++;
        }

        // Reverse nodes between "left" and "right" positions
        ListNode reverseHead = null;
        while (current != null && position <= right) {
            ListNode newNode = new ListNode(current.val);
            newNode.next = reverseHead;
            reverseHead = newNode;
            current = current.next;
            position++;
        }
        dummyHead.next = reverseHead;

        // Move to the end of the reversed segment
        while (dummyHead.next != null) {
            dummyHead = dummyHead.next;
        }

        // Add nodes after the "right" position
        while (current != null) {
            dummyHead.next = new ListNode(current.val);
            dummyHead = dummyHead.next;
            current = current.next;
        }

        return newListPointer.next;
    }

}

/*
 * 🧠 How to Remember Linked List Reversal: The 3-Pointer Mental Model
 *
 * You only need three pointers to reverse a singly linked list:
 *     prev, curr, and next
 *
 * Visual Example:
 *     Original List:  A -> B -> C -> D -> null
 *
 *     Initial State:
 *         prev = null
 *         curr = A
 *         next = B (saved using curr.next)
 *
 * Step-by-step Process:
 * 1. Save the next node:
 *        next = curr.next   // Keep track of what's next
 *
 * 2. Reverse the link:
 *        curr.next = prev   // Reverse the current pointer
 *
 * 3. Move the pointers forward:
 *        prev = curr        // Move prev to current node
 *        curr = next        // Move curr to next node
 *
 * Repeat these steps until curr becomes null.
 *
 * Final State after reversal:
 *     D -> C -> B -> A -> null
 *
 *     prev = D (new head of reversed list)
 *     curr = null (end of list)
 *
 * This pattern is commonly used in both full list reversal and segment-based reversal (e.g., reverse in groups of K).
 */




























































/*
 * LeetCode 92: Reverse Linked List II
 *
 * Given the head of a singly linked list and two positions left and right,
 * reverse the nodes from position left to position right (1-indexed).
 *
 * IMPORTANT:
 * - Reverse only the specified portion.
 * - Do not modify node values.
 * - Only modify next pointers.
 * - Positions are inclusive.
 *
 * Example 1:
 *
 * Input:  head = [1,2,3,4,5], left = 2, right = 4
 * Output: [1,4,3,2,5]
 *
 * Example 2:
 *
 * Input:  head = [5], left = 1, right = 1
 * Output: [5]
 *
 * Example 3:
 *
 * Input:  head = [1,2,3], left = 1, right = 3
 * Output: [3,2,1]
 *
 * Constraints:
 * 1 <= n <= 500
 * 1 <= left <= right <= n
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

public class ReverseLinkedListII {

    /*
     * ============================================================
     * APPROACH 1: ITERATIVE - DUMMY NODE + THREE-POINTER REVERSAL
     * ============================================================
     *
     * OPTIMAL SOLUTION
     *
     * Idea:
     *
     * 1. Reach the node immediately before position left.
     * 2. Reverse exactly (right - left + 1) nodes.
     * 3. Reconnect the reversed portion with the remaining list.
     *
     * POINTERS:
     *
     * dummy:
     *    Dummy node before the original head.
     *
     * beforeLeft:
     *    Node immediately before the reversal range.
     *
     * sublistTail:
     *    Original node at position left.
     *    After reversal, it becomes the tail of the reversed range.
     *
     * prev:
     *    Previous node during reversal.
     *
     * current:
     *    Current node being reversed.
     *
     * nextNode:
     *    Saves the next node before changing current.next.
     *
     * WHY USE A DUMMY NODE?
     *
     * Consider:
     *
     * Input: 1 -> 2 -> 3 -> 4 -> 5
     * left = 1, right = 3
     *
     * The original head itself must change.
     *
     * Without a dummy node, we need a separate condition
     * to handle reversal starting at position 1.
     *
     * With a dummy:
     *
     * dummy -> 1 -> 2 -> 3 -> 4 -> 5
     *
     * beforeLeft = dummy
     *
     * We can use exactly the same pointer operations
     * regardless of whether left is 1 or greater.
     *
     *
     * DETAILED DRY RUN:
     *
     * Input:
     *
     * 1 -> 2 -> 3 -> 4 -> 5
     * left = 2, right = 4
     *
     * STEP 1: Create dummy.
     *
     * dummy -> 1 -> 2 -> 3 -> 4 -> 5
     *
     * STEP 2: Reach beforeLeft.
     *
     * beforeLeft = node 1
     *
     * sublistTail = node 2
     *
     * STEP 3: Reverse the specified range.
     *
     * Number of nodes:
     * right - left + 1 = 4 - 2 + 1 = 3
     *
     * Initially:
     *
     * prev = null
     * current = 2
     *
     * Iteration 1:
     *
     * nextNode = 3
     * 2.next = null
     *
     * prev = 2
     * current = 3
     *
     * Iteration 2:
     *
     * nextNode = 4
     * 3.next = 2
     *
     * prev = 3
     * current = 4
     *
     * Iteration 3:
     *
     * nextNode = 5
     * 4.next = 3
     *
     * prev = 4
     * current = 5
     *
     * Reversed portion:
     *
     * 4 -> 3 -> 2
     *
     * prev points to node 4 (new head).
     * sublistTail points to node 2 (new tail).
     * current points to node 5 (remaining list).
     *
     * STEP 4: Reconnect.
     *
     * beforeLeft.next = prev
     *
     * 1.next = 4
     *
     * sublistTail.next = current
     *
     * 2.next = 5
     *
     * Final:
     *
     * 1 -> 4 -> 3 -> 2 -> 5
     *
     *
     * WHY SAVE sublistTail BEFORE REVERSAL?
     *
     * The original first node of the range becomes its last node.
     *
     * Example:
     *
     * Before:
     * 2 -> 3 -> 4
     *
     * After:
     * 4 -> 3 -> 2
     *
     * Therefore, the original node at position left
     * is exactly the node we need to connect to the
     * remaining list.
     *
     *
     * WHY SAVE nextNode?
     *
     * When reversing:
     *
     * current.next = prev
     *
     * we overwrite the original next pointer.
     *
     * Without saving it first, we lose access to the
     * remaining unprocessed nodes.
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * Let:
     * n = Total number of nodes.
     * k = right - left + 1 = Number of nodes to reverse.
     *
     * 1. Reaching beforeLeft:
     *    - Traverse left - 1 nodes.
     *    - O(left).
     *
     * 2. Reversing the sublist:
     *    - Reverse exactly k nodes.
     *    - O(k).
     *
     * 3. Reconnecting:
     *    - Two pointer assignments.
     *    - O(1).
     *
     * Total:
     *
     * O(left) + O(right - left + 1) + O(1)
     * = O(right + 1)
     * = O(n).
     *
     * More precisely, the algorithm visits only the prefix
     * and the reversal range, not necessarily the entire list.
     *
     *
     * SPACE COMPLEXITY: O(1)
     *
     * - Uses a constant number of node references.
     * - No additional linked list nodes except one dummy node.
     * - No arrays, collections, or recursion.
     * - All modifications happen in-place.
     *
     * Auxiliary space is O(1).
     */
    public ListNode reverseBetween(ListNode head, int left, int right) {

        // No reversal is needed for a single node or single position.
        if (head == null || left == right) {
            return head;
        }

        // Dummy node handles reversal starting at position 1.
        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        // STEP 1: Reach the node immediately before position left.
        ListNode beforeLeft = dummy;

        for (int i = 1; i < left; i++) {
            beforeLeft = beforeLeft.next;
        }

        // STEP 2: Save the original first node of the sublist.
        // After reversal, this node becomes the sublist tail.
        ListNode sublistTail = beforeLeft.next;

        // STEP 3: Reverse exactly (right - left + 1) nodes.
        ListNode prev = null;
        ListNode current = sublistTail;

        int count = right - left + 1;

        for (int i = 0; i < count; i++) {

            // Save the next node before changing the pointer.
            ListNode nextNode = current.next;

            // Reverse current node's connection.
            current.next = prev;

            // Move pointers forward.
            prev = current;
            current = nextNode;
        }

        // STEP 4: Reconnect the reversed sublist.
        //
        // prev = New head of reversed sublist.
        // current = First node after the reversed sublist.
        // sublistTail = Original head, now the reversed sublist tail.

        beforeLeft.next = prev;
        sublistTail.next = current;

        return dummy.next;
    }


    /*
     * ============================================================
     * APPROACH 2: ITERATIVE - HEAD INSERTION TECHNIQUE
     * ============================================================
     *
     * Idea:
     *
     * Instead of reversing the sublist using prev/current/nextNode,
     * repeatedly take the node immediately after sublistTail
     * and move it to the beginning of the sublist.
     *
     * This technique is also called:
     *
     * Head Insertion / Front Insertion.
     *
     *
     * POINTERS:
     *
     * dummy:
     *    Dummy node before the original head.
     *
     * beforeLeft:
     *    Node immediately before the reversal range.
     *
     * sublistTail:
     *    Original first node of the reversal range.
     *    It remains the tail throughout the operation.
     *
     * current:
     *    Node immediately after sublistTail.
     *
     *
     * EXAMPLE:
     *
     * Input:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * left = 2, right = 4
     *
     * Initially:
     *
     * dummy -> 1 -> 2 -> 3 -> 4 -> 5
     *               ^
     *           sublistTail
     *
     * beforeLeft = 1
     *
     * ITERATION 1:
     *
     * Move node 3 before node 2.
     *
     * Before:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * After:
     * 1 -> 3 -> 2 -> 4 -> 5
     *
     * ITERATION 2:
     *
     * Move node 4 before node 3.
     *
     * Before:
     * 1 -> 3 -> 2 -> 4 -> 5
     *
     * After:
     * 1 -> 4 -> 3 -> 2 -> 5
     *
     * Final:
     * 1 -> 4 -> 3 -> 2 -> 5
     *
     *
     * WHY ARE THERE (right - left) ITERATIONS?
     *
     * The first node of the sublist is already in its correct
     * initial position.
     *
     * We need to move each of the remaining nodes in front of it.
     *
     * Number of remaining nodes:
     *
     * (right - left + 1) - 1
     * = right - left
     *
     * Therefore:
     *
     * Number of head-insertion operations = right - left.
     *
     *
     * THREE POINTER ASSIGNMENTS:
     *
     * current = sublistTail.next;
     *
     * 1. Remove current from its original position:
     *
     * sublistTail.next = current.next;
     *
     * 2. Insert current after beforeLeft:
     *
     * current.next = beforeLeft.next;
     *
     * 3. Update the beginning of the sublist:
     *
     * beforeLeft.next = current;
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * 1. Reach beforeLeft:
     *    - Traverse left - 1 nodes.
     *    - O(left).
     *
     * 2. Head insertion:
     *    - Perform right - left iterations.
     *    - Each iteration takes O(1).
     *    - O(right - left).
     *
     * Total:
     * O(left + right - left) = O(right) = O(n).
     *
     *
     * SPACE COMPLEXITY: O(1)
     *
     * - Only a constant number of node references.
     * - No additional collections or recursion.
     * - Existing nodes are rearranged in-place.
     */
    public ListNode reverseBetweenHeadInsertion(
            ListNode head, int left, int right) {

        if (head == null || left == right) {
            return head;
        }

        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        // STEP 1: Reach the node immediately before left.
        ListNode beforeLeft = dummy;

        for (int i = 1; i < left; i++) {
            beforeLeft = beforeLeft.next;
        }

        // Original first node of the sublist.
        // It remains the tail throughout reversal.
        ListNode sublistTail = beforeLeft.next;

        // STEP 2: Repeatedly move the next node to the front.
        for (int i = 0; i < right - left; i++) {

            // Node to be moved to the front.
            ListNode current = sublistTail.next;

            // Remove current from its original position.
            sublistTail.next = current.next;

            // Insert current immediately after beforeLeft.
            current.next = beforeLeft.next;

            // Update the beginning of the sublist.
            beforeLeft.next = current;
        }

        return dummy.next;
    }


    /*
     * ============================================================
     * APPROACH 3: ITERATIVE - DUMMY NODE + REVERSE USING
     *              PREV INITIALIZED TO THE REMAINING LIST
     * ============================================================
     *
     * Idea:
     *
     * This is a variation of Approach 1.
     *
     * Instead of initializing:
     *
     * prev = null
     *
     * initialize:
     *
     * prev = node immediately after position right.
     *
     * This automatically connects the reversed sublist's
     * new tail to the remaining list.
     *
     * Steps:
     *
     * 1. Find beforeLeft.
     * 2. Find the node after right.
     * 3. Initialize prev to that node.
     * 4. Reverse the specified number of nodes.
     * 5. Connect beforeLeft.next to the new sublist head.
     *
     *
     * EXAMPLE:
     *
     * Input:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * left = 2, right = 4
     *
     * afterRight = 5
     *
     * Initialize:
     *
     * prev = 5
     * current = 2
     *
     * Iteration 1:
     * 2.next = 5
     *
     * Iteration 2:
     * 3.next = 2
     *
     * Iteration 3:
     * 4.next = 3
     *
     * Result:
     *
     * 4 -> 3 -> 2 -> 5
     *
     * Finally:
     * 1.next = 4
     *
     * Output:
     * 1 -> 4 -> 3 -> 2 -> 5
     *
     *
     * ADVANTAGE:
     *
     * No separate assignment is needed to connect the
     * reversed sublist tail to the remaining list.
     *
     * The connection is established during reversal.
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * - Finding beforeLeft: O(left).
     * - Finding afterRight: O(right - left + 1).
     * - Reversing the range: O(right - left + 1).
     * - Reconnecting: O(1).
     *
     * Total: O(n).
     *
     *
     * SPACE COMPLEXITY: O(1)
     *
     * - Constant number of pointers.
     * - No additional data structures.
     */
    public ListNode reverseBetweenWithRemainingPointer(
            ListNode head, int left, int right) {

        if (head == null || left == right) {
            return head;
        }

        ListNode dummy = new ListNode(-1);
        dummy.next = head;

        // Find the node immediately before left.
        ListNode beforeLeft = dummy;

        for (int i = 1; i < left; i++) {
            beforeLeft = beforeLeft.next;
        }

        ListNode sublistTail = beforeLeft.next;

        // Find the first node after right.
        ListNode afterRight = sublistTail;

        for (int i = left; i <= right; i++) {
            afterRight = afterRight.next;
        }

        // Initialize prev to the remaining list.
        // This automatically connects the new tail.
        ListNode prev = afterRight;
        ListNode current = sublistTail;

        // Reverse exactly the specified number of nodes.
        for (int i = 0; i < right - left + 1; i++) {

            ListNode nextNode = current.next;

            current.next = prev;

            prev = current;
            current = nextNode;
        }

        // Connect the previous part to the reversed sublist.
        beforeLeft.next = prev;

        return dummy.next;
    }


    /*
     * ============================================================
     * APPROACH 4: RECURSIVE - REVERSE FIRST N NODES
     * ============================================================
     *
     * Idea:
     *
     * Build this problem on top of the classic recursive
     * linked-list reversal problem.
     *
     * We need two recursive operations:
     *
     * 1. reverseN(head, n):
     *    Reverse the first n nodes.
     *
     * 2. reverseBetweenRecursive(head, left, right):
     *    Skip left - 1 nodes and then reverse the next
     *    right - left + 1 nodes.
     *
     *
     * CORE CONCEPT: SUCCESSOR
     *
     * When reversing the first n nodes, we must remember
     * the node immediately after the reversed portion.
     *
     * Example:
     *
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * Reverse first 3 nodes:
     *
     * 3 -> 2 -> 1 -> 4 -> 5
     *
     * Node 4 is called successor.
     *
     * We must connect the original head (node 1),
     * which becomes the new tail, to successor.
     *
     *
     * RECURSION:
     *
     * reverseN(head, n):
     *
     * Base case:
     * If n == 1:
     *     successor = head.next
     *     return head
     *
     * Recursive case:
     *     newHead = reverseN(head.next, n - 1)
     *
     *     head.next.next = head
     *     head.next = successor
     *
     *     return newHead
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * - The recursion skips left - 1 nodes.
     * - Then it reverses right - left + 1 nodes.
     * - Total recursive work is proportional to right.
     *
     *
     * SPACE COMPLEXITY: O(right)
     *
     * - Recursive calls are made for the skipped prefix
     *   and the reversed portion.
     * - Maximum recursion depth is proportional to right.
     * - Each recursive frame uses O(1) local space.
     *
     * WARNING:
     * This approach is elegant for learning recursion,
     * but iterative solutions avoid stack overhead.
     */
    private ListNode successor;

    public ListNode reverseBetweenRecursive(
            ListNode head, int left, int right) {

        if (head == null || left == right) {
            return head;
        }

        // If left == 1, reverse the first right nodes.
        if (left == 1) {
            successor = null;
            return reverseN(head, right);
        }

        // Otherwise, move forward until position left.
        // The recursive call will reverse the required sublist.
        head.next = reverseBetweenRecursive(
                head.next,
                left - 1,
                right - 1
        );

        return head;
    }

    /*
     * Reverse the first n nodes recursively.
     *
     * successor stores the node immediately after the reversed range.
     *
     * Time: O(n)
     * Space: O(n) recursive stack.
     */
    private ListNode reverseN(ListNode head, int n) {

        // Base case: only one node remains in the range.
        if (n == 1) {

            // Save the first node after the reversal range.
            successor = head.next;

            return head;
        }

        // Reverse the remaining n - 1 nodes.
        ListNode newHead = reverseN(head.next, n - 1);

        // Reverse the connection between current and next node.
        head.next.next = head;

        // Connect the new tail to the successor.
        head.next = successor;

        return newHead;
    }


    /*
     * ============================================================
     * APPROACH 5: RECURSIVE - RECURSIVE SINGLE-STEP REVERSAL
     * ============================================================
     *
     * Idea:
     *
     * Recursively move to position left.
     *
     * Once at left, reverse the next (right - left + 1) nodes
     * using recursive pointer reversal.
     *
     * This is another formulation of recursive sublist reversal.
     *
     * Time Complexity: O(n)
     * - Traverses up to position right.
     * - Each node participates in constant work.
     *
     * Space Complexity: O(n)
     * - Recursive call stack can reach depth O(right).
     */
    public ListNode reverseBetweenRecursiveStep(
            ListNode head, int left, int right) {

        if (head == null || left == right) {
            return head;
        }

        return reverseRange(head, left, right, null);
    }

    private ListNode reverseRange(
            ListNode current,
            int left,
            int right,
            ListNode previous) {

        if (current == null) {
            return null;
        }

        // We have reached the node immediately before left.
        if (left == 1) {
            return reverseFirstNRecursive(current, right);
        }

        // Recursively move toward the reversal starting position.
        current.next = reverseRange(
                current.next,
                left - 1,
                right - 1,
                current
        );

        return current;
    }

    /*
     * Recursive reversal of the first n nodes.
     *
     * This helper uses a successor reference to reconnect
     * the remainder of the linked list.
     */
    private ListNode reverseFirstNRecursive(ListNode head, int n) {

        if (n == 1) {

            successor = head.next;

            return head;
        }

        ListNode newHead = reverseFirstNRecursive(head.next, n - 1);

        head.next.next = head;
        head.next = successor;

        return newHead;
    }


    /*
     * ============================================================
     * APPROACH 6: ARRAYLIST OF NODE REFERENCES
     * ============================================================
     *
     * Idea:
     *
     * Store all existing node references in an ArrayList.
     *
     * Reverse the references between indexes:
     *
     * left - 1 and right - 1.
     *
     * Then reconnect all nodes in the resulting order.
     *
     * IMPORTANT:
     * Store references to existing nodes, not node values.
     *
     * This ensures that only node connections are modified.
     *
     *
     * EXAMPLE:
     *
     * Original:
     * 1 -> 2 -> 3 -> 4 -> 5
     *
     * ArrayList:
     * [1, 2, 3, 4, 5]
     *
     * left = 2, right = 4
     *
     * Reverse indexes 1 through 3:
     *
     * [1, 4, 3, 2, 5]
     *
     * Reconnect:
     *
     * 1 -> 4 -> 3 -> 2 -> 5
     *
     *
     * TIME COMPLEXITY: O(n)
     *
     * 1. Store references: O(n).
     * 2. Reverse selected range: O(right - left + 1).
     * 3. Reconnect all nodes: O(n).
     *
     * Total: O(n).
     *
     *
     * SPACE COMPLEXITY: O(n)
     *
     * - ArrayList stores n node references.
     * - Original nodes are reused.
     * - No replacement linked-list nodes are created.
     *
     * This does not satisfy the O(1) auxiliary-space follow-up.
     */
    public ListNode reverseBetweenUsingArrayList(
            ListNode head, int left, int right) {

        if (head == null || left == right) {
            return head;
        }

        java.util.List<ListNode> nodes = new java.util.ArrayList<>();

        // Store references to all existing nodes.
        ListNode current = head;

        while (current != null) {
            nodes.add(current);
            current = current.next;
        }

        // Convert 1-indexed positions to 0-indexed indexes.
        int leftIndex = left - 1;
        int rightIndex = right - 1;

        // Reverse references inside the selected range.
        while (leftIndex < rightIndex) {

            ListNode temp = nodes.get(leftIndex);

            nodes.set(leftIndex, nodes.get(rightIndex));
            nodes.set(rightIndex, temp);

            leftIndex++;
            rightIndex--;
        }

        // Reconnect all original nodes in their new order.
        for (int i = 0; i < nodes.size() - 1; i++) {
            nodes.get(i).next = nodes.get(i + 1);
        }

        // Terminate the final node to avoid stale links.
        nodes.get(nodes.size() - 1).next = null;

        return nodes.get(0);
    }


    /*
     * ============================================================
     * APPROACH 7: ARRAY OF NODE REFERENCES
     * ============================================================
     *
     * Same algorithm as Approach 6, but uses an array instead
     * of an ArrayList.
     *
     * Time Complexity: O(n)
     * - Count nodes: O(n).
     * - Populate array: O(n).
     * - Reverse selected range: O(right - left + 1).
     * - Reconnect: O(n).
     *
     * Space Complexity: O(n)
     * - Array stores n node references.
     */
    public ListNode reverseBetweenUsingArray(
            ListNode head, int left, int right) {

        if (head == null || left == right) {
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

        // STEP 3: Reverse selected references.
        int leftIndex = left - 1;
        int rightIndex = right - 1;

        while (leftIndex < rightIndex) {

            ListNode temp = nodes[leftIndex];

            nodes[leftIndex] = nodes[rightIndex];
            nodes[rightIndex] = temp;

            leftIndex++;
            rightIndex--;
        }

        // STEP 4: Reconnect nodes.
        for (int i = 0; i < size - 1; i++) {
            nodes[i].next = nodes[i + 1];
        }

        // Prevent stale connections.
        nodes[size - 1].next = null;

        return nodes[0];
    }


    /*
     * ============================================================
     * APPROACH COMPARISON
     * ============================================================
     *
     * Let:
     * n = Total number of nodes.
     * k = right - left + 1.
     *
     * +--------------------------------------+----------+----------+
     * | Approach                             | Time     | Space    |
     * +--------------------------------------+----------+----------+
     * | Dummy + Three-Pointer Reversal       | O(n)     | O(1)     |
     * | Head Insertion                       | O(n)     | O(1)     |
     * | Reverse with Remaining Pointer       | O(n)     | O(1)     |
     * | Recursive reverseN                   | O(n)     | O(n)     |
     * | Recursive single-step reversal       | O(n)     | O(n)     |
     * | ArrayList of Node References          | O(n)     | O(n)     |
     * | Array of Node References              | O(n)     | O(n)     |
     * +--------------------------------------+----------+----------+
     *
     *
     * INTERVIEW RECOMMENDATION:
     *
     * Master these two approaches:
     *
     * 1. APPROACH 1: Dummy + Three-Pointer Reversal.
     *
     *    This follows the standard linked-list reversal pattern.
     *    It is easy to generalize to other sublist reversal problems.
     *
     * 2. APPROACH 2: Head Insertion.
     *
     *    This is a particularly useful pointer manipulation technique.
     *    It reverses a sublist without explicitly running a
     *    conventional prev/current/next reversal loop.
     *
     *
     * IMPORTANT CONNECTION TO OTHER PROBLEMS:
     *
     * 1. Reverse Linked List:
     *    Reverse the entire list.
     *
     * 2. Reverse Linked List II:
     *    Reverse a specified range.
     *
     * 3. Reverse Nodes in k-Group:
     *    Reverse consecutive groups of fixed size k.
     *
     * 4. Swap Nodes in Pairs:
     *    Reverse groups of exactly two nodes.
     *
     * 5. Reorder List:
     *    Find middle + reverse second half + merge.
     *
     * These problems share the same core pointer manipulation skills.
     *
     *
     * EDGE CASES:
     *
     * 1. Single node:
     *    [5], left = 1, right = 1
     *    -> [5]
     *
     * 2. left == right:
     *    [1,2,3], left = 2, right = 2
     *    -> [1,2,3]
     *
     * 3. Reverse entire list:
     *    [1,2,3,4], left = 1, right = 4
     *    -> [4,3,2,1]
     *
     * 4. Reverse from head:
     *    [1,2,3,4,5], left = 1, right = 3
     *    -> [3,2,1,4,5]
     *
     * 5. Reverse until tail:
     *    [1,2,3,4,5], left = 3, right = 5
     *    -> [1,2,5,4,3]
     *
     * 6. Reverse middle portion:
     *    [1,2,3,4,5], left = 2, right = 4
     *    -> [1,4,3,2,5]
     *
     *
     * COMMON INTERVIEW MISTAKES:
     *
     * 1. Forgetting that positions are 1-indexed.
     *    Convert to 0-indexed only when using arrays.
     *
     * 2. Losing the remaining list.
     *    Save nextNode before reversing current.next.
     *
     * 3. Forgetting to reconnect beforeLeft.next.
     *    Otherwise, the original prefix will not point to
     *    the new head of the reversed portion.
     *
     * 4. Forgetting to reconnect the sublist tail.
     *    The original first node becomes the new tail.
     *
     * 5. Not using a dummy node.
     *    Reversing from position 1 requires special handling
     *    without a dummy node.
     *
     * 6. Using right - left instead of right - left + 1.
     *    Both positions are inclusive.
     *
     *    Number of nodes:
     *    right - left + 1.
     */
}
